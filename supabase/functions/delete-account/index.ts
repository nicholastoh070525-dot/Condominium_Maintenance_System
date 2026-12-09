import { createClient } from "npm:@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

Deno.serve(async (request) => {
  if (request.method === "OPTIONS") {
    return json({ ok: true });
  }
  if (request.method !== "POST") {
    return json({ error: "Method not allowed." }, 405);
  }

  try {
    const authHeader = request.headers.get("Authorization") ?? "";
    if (!authHeader.startsWith("Bearer ")) {
      return json({ error: "Authentication is required." }, 401);
    }

    const supabaseUrl = requireEnv("SUPABASE_URL");
    const anonKey = requireEnv("SUPABASE_ANON_KEY");
    const serviceRoleKey = requireEnv("SUPABASE_SERVICE_ROLE_KEY");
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

    const userId = authData.user.id;
    const admin = createClient(supabaseUrl, serviceRoleKey, {
      auth: { persistSession: false },
    });

    const { error: deleteDataError } = await admin.rpc(
      "delete_condotrack_account_data",
      { target_user_id: userId },
    );
    if (deleteDataError) throw deleteDataError;

    await deleteUserStorage(admin, userId);

    const { error: deleteUserError } = await admin.auth.admin.deleteUser(
      userId,
      false,
    );
    if (deleteUserError) throw deleteUserError;

    return json({ deleted: true });
  } catch (error) {
    console.error("delete-account failed", error);
    return json({
      error: error instanceof Error ? error.message : "Account deletion failed.",
    }, 500);
  }
});

async function deleteUserStorage(
  admin: ReturnType<typeof createClient>,
  userId: string,
) {
  for (const bucketName of ["condotrack-avatars", "condotrack-maintenance-images"]) {
    const bucket = admin.storage.from(bucketName);
    const { data: entries, error } = await bucket.list(userId, { limit: 1000 });
    if (error) throw error;
    const paths = (entries ?? []).map((entry) => `${userId}/${entry.name}`);
    if (paths.length > 0) {
      const { error: removeError } = await bucket.remove(paths);
      if (removeError) throw removeError;
    }
  }
}

function requireEnv(name: string): string {
  const value = Deno.env.get(name)?.trim();
  if (!value) throw new Error(`${name} is not configured.`);
  return value;
}

function json(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      ...corsHeaders,
      "Content-Type": "application/json",
    },
  });
}
