package com.example.maharti.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.R
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.data.repository.ReviewExchangeSnapshot
import com.example.maharti.viewmodel.ReviewExchangeUiState
import com.example.maharti.viewmodel.ReviewExchangeViewModel
import com.example.maharti.viewmodel.ReviewFormState
import com.example.maharti.viewmodel.ReviewValidationError

@Composable
fun ReviewExchangeRoute(
    repository: MahartiRepository,
    exchangeId: Long,
    reviewerId: Long,
    onBackClick: () -> Unit,
    onReviewSubmitted: () -> Unit,
    viewModel: ReviewExchangeViewModel = viewModel(
        key = "review_exchange_${exchangeId}_$reviewerId",
        factory = ReviewExchangeViewModel.Factory(repository, exchangeId, reviewerId)
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    ReviewExchangeScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetryClick = { viewModel.loadExchange() },
        onRatingSelected = viewModel::onRatingSelected,
        onCommentChanged = viewModel::onCommentChanged,
        onSubmitClick = { viewModel.submitReview(onReviewSubmitted) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewExchangeScreen(
    uiState: ReviewExchangeUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onRatingSelected: (Int) -> Unit,
    onCommentChanged: (String) -> Unit,
    onSubmitClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.review_screen_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (uiState) {
            is ReviewExchangeUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is ReviewExchangeUiState.NotFound -> {
                ReviewStatusMessage(
                    message = stringResource(R.string.review_not_found),
                    onRetryClick = onRetryClick,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is ReviewExchangeUiState.Error -> {
                ReviewStatusMessage(
                    message = stringResource(R.string.review_load_error),
                    onRetryClick = onRetryClick,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is ReviewExchangeUiState.Ready -> {
                ReviewExchangeContent(
                    exchange = uiState.exchange,
                    form = uiState.form,
                    onRatingSelected = onRatingSelected,
                    onCommentChanged = onCommentChanged,
                    onSubmitClick = onSubmitClick,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun ReviewExchangeContent(
    exchange: ReviewExchangeSnapshot,
    form: ReviewFormState,
    onRatingSelected: (Int) -> Unit,
    onCommentChanged: (String) -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.review_partner_label, exchange.partnerName),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = exchange.partnerMajor,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Text(
                    text = stringResource(
                        R.string.review_skills_summary,
                        exchange.skillLearned,
                        exchange.skillOffered
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!exchange.sessionDateText.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.review_session_date, exchange.sessionDateText),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        exchange.existingReview?.let { previous ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(
                            R.string.review_previous_submitted,
                            previous.ratingValue
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.review_rating_prompt),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        val isSelected = star <= form.selectedRating
                        IconButton(
                            onClick = { onRatingSelected(star) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = stringResource(R.string.review_star_desc, star),
                                tint = if (isSelected) Color(0xFFFFB300) else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                if (form.selectedRating > 0) {
                    Text(
                        text = stringResource(R.string.review_selected_score, form.selectedRating),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = form.comment,
                onValueChange = { onCommentChanged(it.take(ReviewExchangeViewModel.MAX_COMMENT_LENGTH)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                label = { Text(text = stringResource(R.string.review_comment_label)) },
                placeholder = { Text(text = stringResource(R.string.review_comment_placeholder)) },
                isError = form.validationError == ReviewValidationError.COMMENT_TOO_LONG,
                shape = RoundedCornerShape(14.dp),
                maxLines = 5
            )
            Text(
                text = stringResource(
                    R.string.review_char_counter,
                    form.comment.length,
                    ReviewExchangeViewModel.MAX_COMMENT_LENGTH
                ),
                style = MaterialTheme.typography.labelSmall,
                color = if (form.comment.length > ReviewExchangeViewModel.MAX_COMMENT_LENGTH) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.align(Alignment.End)
            )
        }

        form.validationError?.let { error ->
            val errorText = when (error) {
                ReviewValidationError.MISSING_RATING -> stringResource(R.string.review_error_missing_rating)
                ReviewValidationError.COMMENT_TOO_LONG -> stringResource(
                    R.string.review_error_comment_too_long,
                    ReviewExchangeViewModel.MAX_COMMENT_LENGTH
                )
                ReviewValidationError.SUBMIT_FAILED -> stringResource(R.string.review_error_submit_failed)
            }
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onSubmitClick,
            enabled = !form.isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (form.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = stringResource(R.string.review_submit_button),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ReviewStatusMessage(
    message: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = onRetryClick) {
            Text(text = stringResource(R.string.common_retry))
        }
    }
}