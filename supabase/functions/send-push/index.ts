import { createClient } from "npm:@supabase/supabase-js@2";
import { JWT } from "npm:google-auth-library@9";

type NotificationEvent = {
  event_type: string;
  category: string;
  title: string;
  body: string;
  route: string;
  recipient_id?: string | null;
  recipient_role?: string | null;
  audience?: "CURRENT_USER" | "USER" | "ROLE" | "ALL" | string;
  dedup_key: string;
  metadata?: Record<string, string>;
};

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

const allowedCategories = new Set([
  "LOGIN",
  "MAINTENANCE",
  "PAYMENT",
  "BOOKING",
  "ANNOUNCEMENT",
  "LOST_FOUND",
  "VISITOR",
]);

Deno.serve(async (request) => {
  if (request.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const authHeader = request.headers.get("Authorization") ?? "";
    if (!authHeader.startsWith("Bearer ")) {
      return json({ error: "Authentication is required." }, 401);
    }

    const supabaseUrl = requireEnv("SUPABASE_URL");
    const anonKey = requireEnv("SUPABASE_ANON_KEY");
    const serviceRoleKey = requireEnv("SUPABASE_SERVICE_ROLE_KEY");
    const serviceAccount = JSON.parse(
      requireEnv("FIREBASE_SERVICE_ACCOUNT"),
    ) as {
      project_id: string;
      client_email: string;
      private_key: string;
    };

    const accessToken = authHeader.slice("Bearer ".length).trim();
    const userClient = createClient(supabaseUrl, anonKey, {
      global: { headers: { Authorization: authHeader } },
      auth: { persistSession: false },
    });
    const { data: authData, error: authError } =
      await userClient.auth.getUser(accessToken);
    if (authError || !authData.user) {
      return json({ error: "The sign-in session is not valid." }, 401);
    }

    const event = await request.json() as NotificationEvent;
    validateEvent(event);
    const admin = createClient(supabaseUrl, serviceRoleKey, {
      auth: { persistSession: false },
    });

    const recipientIds = await resolveRecipients(
      admin,
      event,
      authData.user.id,
    );
    if (recipientIds.length === 0) {
      return json({ inserted: 0, delivered: 0, message: "No matching recipients." });
    }

    const rows = recipientIds.map((recipientId) => ({
      recipient_id: recipientId,
      category: event.category,
      title: event.title.trim(),
      body: event.body.trim(),
      route: event.route.trim(),
      dedup_key: `${event.dedup_key}:${recipientId}`,
      metadata: event.metadata ?? {},
    }));
    const { error: insertError } = await admin
      .from("condotrack_notifications")
      .upsert(rows, {
        onConflict: "dedup_key",
        ignoreDuplicates: true,
      });
    if (insertError) throw insertError;

    const { data: notifications, error: notificationError } = await admin
      .from("condotrack_notifications")
      .select("id, recipient_id, title, body, category, route, metadata")
      .in("dedup_key", rows.map((row) => row.dedup_key));
    if (notificationError) throw notificationError;

    const pushResult = await sendToDevices(
      admin,
      serviceAccount,
      notifications ?? [],
    );
    return json({
      inserted: notifications?.length ?? 0,
      delivered: pushResult.delivered,
      failed: pushResult.failed,
    });
  } catch (error) {
    console.error("send-push failed", error);
    return json({
      error: error instanceof Error ? error.message : "Push delivery failed.",
    }, 500);
  }
});

async function resolveRecipients(
  admin: ReturnType<typeof createClient>,
  event: NotificationEvent,
  callerId: string,
): Promise<string[]> {
  if (event.audience === "CURRENT_USER") return [callerId];
  if (event.audience === "USER") {
    return event.recipient_id ? [event.recipient_id] : [callerId];
  }

  let query = admin.from("condotrack_profiles").select("user_id");
  if (event.audience === "ROLE") {
    const role = event.recipient_role?.trim().toUpperCase();
    if (role !== "RESIDENT" && role !== "MANAGEMENT") {
      throw new Error("recipient_role must be RESIDENT or MANAGEMENT.");
    }
    query = query.eq("role", role);
  }

  const { data, error } = await query;
  if (error) throw error;
  return [...new Set((data ?? []).map((row) => row.user_id))];
}

async function sendToDevices(
  admin: ReturnType<typeof createClient>,
  serviceAccount: {
    project_id: string;
    client_email: string;
    private_key: string;
  },
  notifications: Array<{
    id: string;
    recipient_id: string;
    title: string;
    body: string;
    category: string;
    route: string;
    metadata?: Record<string, string>;
  }>,
) {
  if (notifications.length === 0) return { delivered: 0, failed: 0 };
  const recipientIds = [...new Set(notifications.map((row) => row.recipient_id))];
  const { data: tokenRows, error: tokenError } = await admin
    .from("condotrack_device_tokens")
    .select("token, user_id")
    .in("user_id", recipientIds);
  if (tokenError) throw tokenError;

  const tokensByUser = new Map<string, string[]>();
  for (const row of tokenRows ?? []) {
    const tokens = tokensByUser.get(row.user_id) ?? [];
    tokens.push(row.token);
    tokensByUser.set(row.user_id, tokens);
  }

  const authClient = new JWT({
    email: serviceAccount.client_email,
    key: serviceAccount.private_key.replace(/\\n/g, "\n"),
    scopes: ["https://www.googleapis.com/auth/firebase.messaging"],
  });
  const accessToken = await authClient.getAccessToken();
  if (!accessToken.token) throw new Error("Firebase access token was not created.");

  let delivered = 0;
  let failed = 0;
  const staleTokens: string[] = [];

  for (const notification of notifications) {
    const userTokens = tokensByUser.get(notification.recipient_id) ?? [];
    const targetDeviceToken = notification.metadata?._target_device_token;
    const deliveryTokens = targetDeviceToken
      ? userTokens.filter((token) => token === targetDeviceToken)
      : userTokens;
    for (const token of deliveryTokens) {
      const response = await fetch(
        `https://fcm.googleapis.com/v1/projects/${serviceAccount.project_id}/messages:send`,
        {
          method: "POST",
          headers: {
            Authorization: `Bearer ${accessToken.token}`,
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            message: {
              token,
              data: {
                title: notification.title,
                body: notification.body,
                category: notification.category,
                route: notification.route,
                notification_id: notification.id,
              },
              android: {
                priority: "high",
              },
            },
          }),
        },
      );
      if (response.ok) {
        delivered += 1;
      } else {
        failed += 1;
        const errorBody = await response.text();
        if (errorBody.includes("UNREGISTERED") || response.status === 404) {
          staleTokens.push(token);
        }
      }
    }
  }

  if (staleTokens.length > 0) {
    await admin.from("condotrack_device_tokens").delete().in("token", staleTokens);
  }
  return { delivered, failed };
}

function validateEvent(event: NotificationEvent) {
  if (!allowedCategories.has(event.category)) {
    throw new Error("Unsupported notification category.");
  }
  if (!event.title?.trim() || !event.body?.trim()) {
    throw new Error("Notification title and body are required.");
  }
  if (!event.route?.trim() || !event.dedup_key?.trim()) {
    throw new Error("Notification route and dedup key are required.");
  }
}

function requireEnv(name: string): string {
  const value = Deno.env.get(name);
  if (!value) throw new Error(`${name} is not configured.`);
  return value;
}

function json(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}
