package com.example.maharti.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.R
import com.example.maharti.data.local.SkillType
import com.example.maharti.data.repository.CategoryOption
import com.example.maharti.data.repository.SkillOption
import com.example.maharti.ui.theme.BrandPurple
import com.example.maharti.ui.theme.CardLavender
import com.example.maharti.ui.theme.MahartiTheme
import com.example.maharti.ui.theme.MutedText
import com.example.maharti.ui.theme.PrimaryDarkText
import com.example.maharti.ui.theme.SoftMint
import com.example.maharti.ui.theme.WarmOffWhite
import com.example.maharti.viewmodel.BuildProfileUiState

@Composable
fun BuildProfileScreen(
    uiState: BuildProfileUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onCategorySelected: (Long) -> Unit,
    onSkillToggled: (Long, SkillType) -> Unit,
    onAddSkillTextChanged: (String) -> Unit,
    onAddSkillTypeSelected: (SkillType) -> Unit,
    onAddSkill: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val currentCategory = uiState.categories.firstOrNull { it.id == uiState.selectedCategoryId }
    val visibleSkills = uiState.allSkills.filter { it.categoryId == uiState.selectedCategoryId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                colors = IconButtonDefaults.iconButtonColors(containerColor = CardLavender),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.common_back),
                    tint = BrandPurple
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BrandPurple
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.build_profile_title),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryDarkText
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.build_profile_subtitle),
            fontSize = 14.sp,
            color = MutedText,
            lineHeight = 20.sp
        )

        if (uiState.isLoading) {
            Spacer(modifier = Modifier.height(18.dp))
            CircularProgressIndicator(color = BrandPurple)
        }
        uiState.loadErrorRes?.let { errorRes ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = stringResource(errorRes), color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onRetry) {
                Text(stringResource(R.string.common_retry))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.build_choose_category),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = PrimaryDarkText
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (uiState.categories.isEmpty() && !uiState.isLoading) {
            Text(stringResource(R.string.build_no_categories), color = MutedText)
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.categories.forEach { category ->
                    FilterChip(
                        selected = category.id == uiState.selectedCategoryId,
                        onClick = { onCategorySelected(category.id) },
                        label = { Text(category.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CardLavender,
                            selectedLabelColor = BrandPurple
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        SkillSelectionPanel(
            title = stringResource(R.string.build_teach_section),
            skills = visibleSkills,
            selectedSkillIds = uiState.selectedTeachSkillIds,
            type = SkillType.TEACH,
            emptyText = if (currentCategory == null) {
                stringResource(R.string.build_choose_category_first)
            } else {
                stringResource(R.string.build_no_skills_in_category, currentCategory.name)
            },
            panelColor = CardLavender,
            selectedChipColor = Color(0xFFFFB300),
            selectedTextColor = PrimaryDarkText,
            onSkillToggled = onSkillToggled
        )

        Spacer(modifier = Modifier.height(16.dp))
        SkillSelectionPanel(
            title = stringResource(R.string.build_learn_section),
            skills = visibleSkills,
            selectedSkillIds = uiState.selectedLearnSkillIds,
            type = SkillType.LEARN,
            emptyText = if (currentCategory == null) {
                stringResource(R.string.build_choose_category_first)
            } else {
                stringResource(R.string.build_no_skills_in_category, currentCategory.name)
            },
            panelColor = SoftMint,
            selectedChipColor = Color(0xFF00695C),
            selectedTextColor = Color.White,
            onSkillToggled = onSkillToggled
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.build_add_skill_heading),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = PrimaryDarkText
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = uiState.addSkillType == SkillType.TEACH,
                onClick = { onAddSkillTypeSelected(SkillType.TEACH) },
                label = { Text(stringResource(R.string.build_add_as_teach)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFFFB300),
                    selectedLabelColor = PrimaryDarkText
                )
            )
            FilterChip(
                selected = uiState.addSkillType == SkillType.LEARN,
                onClick = { onAddSkillTypeSelected(SkillType.LEARN) },
                label = { Text(stringResource(R.string.build_add_as_learn)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF00695C),
                    selectedLabelColor = Color.White
                )
            )
        }
        OutlinedTextField(
            value = uiState.addSkillText,
            onValueChange = onAddSkillTextChanged,
            label = { Text(stringResource(R.string.build_add_skill_label)) },
            placeholder = { Text(stringResource(R.string.build_add_skill_placeholder)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            isError = uiState.addSkillErrorRes != null,
            supportingText = {
                uiState.addSkillErrorRes?.let { Text(stringResource(it)) }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = BrandPurple,
                unfocusedBorderColor = Color(0xFFE0D8EC)
            ),
            singleLine = true
        )
        Button(
            onClick = onAddSkill,
            enabled = !uiState.isLoading && !uiState.isSaving && currentCategory != null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.build_add_skill_button))
        }

        uiState.saveErrorRes?.let { errorRes ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(errorRes),
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onSave,
            enabled = !uiState.isLoading && !uiState.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = stringResource(R.string.build_save_button),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SkillSelectionPanel(
    title: String,
    skills: List<SkillOption>,
    selectedSkillIds: Set<Long>,
    type: SkillType,
    emptyText: String,
    panelColor: Color,
    selectedChipColor: Color,
    selectedTextColor: Color,
    onSkillToggled: (Long, SkillType) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = panelColor
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (type == SkillType.TEACH) BrandPurple else Color(0xFF006064),
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (skills.isEmpty()) {
                Text(text = emptyText, color = MutedText, fontSize = 13.sp)
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    skills.forEach { skill ->
                        val selected = skill.id in selectedSkillIds
                        FilterChip(
                            selected = selected,
                            onClick = { onSkillToggled(skill.id, type) },
                            label = { Text(skill.name) },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                selectedContainerColor = selectedChipColor,
                                labelColor = MutedText,
                                selectedLabelColor = selectedTextColor,
                                selectedLeadingIconColor = selectedTextColor
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BuildProfileScreenPreview() {
    val categories = listOf(CategoryOption(1, "Office Tools"), CategoryOption(2, "Design"))
    val skills = listOf(
        SkillOption(1, "PowerPoint", 1, "Office Tools"),
        SkillOption(2, "Excel", 1, "Office Tools"),
        SkillOption(3, "Logo Design", 2, "Design")
    )
    MahartiTheme {
        BuildProfileScreen(
            uiState = BuildProfileUiState(
                categories = categories,
                skills = skills,
                selectedTeachSkillIds = setOf(1),
                selectedLearnSkillIds = setOf(3),
                selectedCategoryId = 1,
                isLoading = false
            ),
            onBack = {},
            onRetry = {},
            onCategorySelected = {},
            onSkillToggled = { _, _ -> },
            onAddSkillTextChanged = {},
            onAddSkillTypeSelected = {},
            onAddSkill = {},
            onSave = {}
        )
    }
}
