package com.example.condominium_maintenance_system.data.repository

import com.example.condominium_maintenance_system.data.model.LostFoundCommentRow
import com.example.condominium_maintenance_system.data.model.LostFoundItemRow
import com.example.condominium_maintenance_system.data.model.NewLostFoundCommentPayload
import com.example.condominium_maintenance_system.data.model.NewLostFoundItemPayload
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.model.LostFoundComment
import com.example.condominium_maintenance_system.data.model.LostFoundItem
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import io.github.jan.supabase.postgrest.from

private const val ITEM_TABLE = "condotrack_lost_found_items"
private const val COMMENT_TABLE = "condotrack_lost_found_comments"

class LostFoundRepository {
    private val client
        get() = SupabaseProvider.client

    suspend fun getAll(): List<LostFoundItem> {
        val commentsByItem = client.from(COMMENT_TABLE)
            .select()
            .decodeList<LostFoundCommentRow>()
            .map { it.toDomain() }
            .sortedBy { it.createdAt }
            .groupBy { it.itemId }

        return client.from(ITEM_TABLE)
            .select()
            .decodeList<LostFoundItemRow>()
            .map { it.toDomain(commentsByItem[it.id].orEmpty()) }
            .sortedByDescending { it.createdAt }
    }

    suspend fun createItem(
        profile: UserProfile,
        kind: String,
        title: String,
        description: String,
        contact: String
    ) {
        client.from(ITEM_TABLE).insert(
            NewLostFoundItemPayload(
                authorId = profile.id,
                authorRole = profile.role.name,
                kind = kind,
                title = title,
                description = description,
                contact = contact,
                status = "UNCLAIMED"
            )
        )
    }

    suspend fun updateStatus(itemId: String, status: String, ownerId: String) {
        client.from(ITEM_TABLE).update(
            { set("status", status) }
        ) {
            filter {
                eq("id", itemId)
                eq("author_id", ownerId)
            }
        }

        val updated = client.from(ITEM_TABLE)
            .select { filter { eq("id", itemId) } }
            .decodeList<LostFoundItemRow>()
            .firstOrNull()
            ?: error("Post not found.")
        check(updated.status == status) { "Post could not be updated." }
    }

    suspend fun deleteItem(itemId: String) {
        client.from(ITEM_TABLE).delete {
            filter { eq("id", itemId) }
        }

        // 删除后读回来确认真的删掉了;评论由数据库的 cascade 一起删除
        val remaining = client.from(ITEM_TABLE)
            .select { filter { eq("id", itemId) } }
            .decodeList<LostFoundItemRow>()
        check(remaining.isEmpty()) { "Post could not be deleted." }
    }

    suspend fun addComment(profile: UserProfile, itemId: String, body: String) {
        client.from(COMMENT_TABLE).insert(
            NewLostFoundCommentPayload(
                itemId = itemId,
                authorId = profile.id,
                authorRole = profile.role.name,
                body = body
            )
        )
    }

    suspend fun deleteComment(commentId: String) {
        client.from(COMMENT_TABLE).delete {
            filter { eq("id", commentId) }
        }

        val remaining = client.from(COMMENT_TABLE)
            .select { filter { eq("id", commentId) } }
            .decodeList<LostFoundCommentRow>()
        check(remaining.isEmpty()) { "Comment could not be deleted." }
    }

    private fun LostFoundItemRow.toDomain(comments: List<LostFoundComment>) = LostFoundItem(
        title = title,
        detail = description,
        status = status,
        kind = kind,
        id = id,
        contact = contact,
        authorId = authorId,
        authorRole = UserRole.fromDatabase(authorRole),
        createdAt = createdAt.orEmpty(),
        comments = comments
    )

    private fun LostFoundCommentRow.toDomain() = LostFoundComment(
        id = id,
        itemId = itemId,
        body = body,
        authorId = authorId,
        authorRole = UserRole.fromDatabase(authorRole),
        createdAt = createdAt.orEmpty()
    )
}
