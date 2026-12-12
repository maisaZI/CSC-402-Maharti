package com.example.maharti.data.repository

import com.example.maharti.data.local.SkillType
import kotlinx.coroutines.flow.Flow

data class CategoryOption(
    val id: Long,
    val name: String
)

data class SkillOption(
    val id: Long,
    val name: String,
    val categoryId: Long,
    val categoryName: String
)

data class ProfileSkillSelection(
    val skillId: Long,
    val name: String,
    val categoryId: Long,
    val type: SkillType
)

data class RecommendedStudent(
    val id: Long,
    val name: String,
    val major: String,
    val rating: Double?,
    val reviewCount: Int,
    val teachesSkill: String?,
    val learnsSkill: String?,
    val teachesMatch: String?,
    val learnsMatch: String?,
    val matchCount: Int
)

data class HomeSnapshot(
    val userName: String?,
    val categories: List<CategoryOption>,
    val teachSkills: List<String>,
    val learnSkills: List<String>,
    val recommendations: List<RecommendedStudent>
)

data class BuildProfileSnapshot(
    val categories: List<CategoryOption>,
    val skills: List<SkillOption>,
    val selectedSkills: List<ProfileSkillSelection>
)

data class SearchStudent(
    val id: Long,
    val name: String,
    val major: String,
    val skills: List<ProfileSkillSelection>,
    val rating: Double?
)

data class SearchSnapshot(
    val categories: List<CategoryOption>,
    val offeredSkillIds: Set<Long>,
    val students: List<SearchStudent>
)

interface MahartiRepository {
    fun observeSearch(userId: Long): Flow<SearchSnapshot>
    suspend fun requestPasswordReset(email: String)

    fun observeHome(userId: Long): Flow<HomeSnapshot>
    fun observeBuildProfile(userId: Long): Flow<BuildProfileSnapshot>
    suspend fun saveProfile(userId: Long, skills: List<ProfileSkillSelection>)
    suspend fun seedSampleDataIfNeeded()
}

object MahartiDemoAccount {
    const val USER_ID: Long = 1L
}
