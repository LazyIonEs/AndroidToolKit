package org.tool.kit.domain.repository

import org.tool.kit.domain.signing.SigningCredentials

/** 下拉列表仅使用路径和别名，选中后再读取密码。 */
data class SavedSigningProfile(val path: String, val alias: String)

interface SigningProfileRepository {
    suspend fun list(): List<SavedSigningProfile>
    suspend fun load(profile: SavedSigningProfile): SigningCredentials?

    /** 更新同一路径和别名的记录，返回按最近使用排序的列表。 */
    suspend fun save(credentials: SigningCredentials): List<SavedSigningProfile>

    /** 原子替换指定签名配置并保留原列表位置（若新路径和别名与其它记录冲突则去重）。 */
    suspend fun replace(previous: SavedSigningProfile, credentials: SigningCredentials): List<SavedSigningProfile>

    /** 删除指定签名配置，返回更新后的列表。 */
    suspend fun delete(profile: SavedSigningProfile): List<SavedSigningProfile>
}
