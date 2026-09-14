package com.yy21120.skycast.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import com.yy21120.skycast.data.AssessmentFactor
import com.yy21120.skycast.data.City
import com.yy21120.skycast.data.OpportunitiesResponse
import com.yy21120.skycast.data.OpportunityDataSource
import com.yy21120.skycast.data.OpportunityResult
import com.yy21120.skycast.data.SourceReference
import com.yy21120.skycast.data.SunsetOpportunity
import com.yy21120.skycast.data.SunsetOutcome
import com.yy21120.skycast.ui.theme.SkyCastTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SkyCastNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun cardOpensCompleteCachedDetailAndReturnsToList() {
        var openedUrl: String? = null
        composeRule.setContent {
            SkyCastTheme {
                SkyCastNavHost(
                    result = cachedResult(),
                    onRetry = {},
                    onOpenSource = { openedUrl = it },
                    agentState = AgentUiState(revealedModules = setOf(AgentModule.FORECAST)),
                )
            }
        }

        composeRule
            .onNodeWithTag("agent-conversation-scroll")
            .performScrollToNode(hasTestTag("opportunity-card-wuhan-sunset-2026-08-26"))
        composeRule
            .onNodeWithTag("opportunity-card-wuhan-sunset-2026-08-26")
            .performClick()

        composeRule.onNodeWithText("武汉晚霞评估详情").assertIsDisplayed()
        composeRule.onNodeWithText("离线缓存", substring = true).assertIsDisplayed()
        val detailList = composeRule.onNodeWithTag("opportunity-detail")
        detailList.performScrollToNode(hasText("日落时刻"))
        composeRule.onNodeWithText("日落时刻").assertIsDisplayed()
        detailList.performScrollToNode(hasText("未校准规则基线值"))
        composeRule.onNodeWithText("未校准规则基线值").assertIsDisplayed()
        detailList.performScrollToNode(hasText("云层配置"))
        composeRule.onNodeWithText("云层配置").assertIsDisplayed()
        detailList.performScrollToNode(hasText("降水概率"))
        composeRule.onNodeWithText("降水概率").assertIsDisplayed()
        detailList.performScrollToNode(hasText("打开来源"))
        composeRule.onNodeWithText("打开来源").performClick()
        composeRule.runOnIdle {
            assertEquals("https://example.com/weather", openedUrl)
        }

        detailList.performScrollToNode(hasText("← 返回"))
        composeRule.onNodeWithText("← 返回").performClick()
        composeRule
            .onNodeWithTag("opportunity-list")
            .performScrollToNode(hasText("晚霞摄影 Agent"))
        composeRule.onNodeWithText("晚霞摄影 Agent").assertIsDisplayed()
    }

    @Test
    fun homeShowsMapAndConversationalAgent() {
        composeRule.setContent {
            SkyCastTheme {
                SkyCastNavHost(
                    result = cachedResult(),
                    onRetry = {},
                    onOpenSource = {},
                    agentState = AgentUiState(revealedModules = setOf(AgentModule.MAP)),
                )
            }
        }

        composeRule.onNodeWithTag("sun-path-visualization").assertIsDisplayed()
        composeRule.onNodeWithTag("agent-glass-panel").assertIsDisplayed()
        composeRule.onNodeWithTag("wuhan-shooting-map").assertIsDisplayed()
        composeRule.onNodeWithTag("agent-input").assertIsDisplayed()
        composeRule.onNodeWithText("晚霞摄影 Agent").assertIsDisplayed()

        composeRule.onNodeWithTag("sun-path-visualization").performTouchInput { swipeDown() }
        composeRule.onNodeWithText("65%").assertIsDisplayed()
        composeRule.onNodeWithTag("sun-path-visualization").performTouchInput { swipeUp() }
        assertTrue(composeRule.onAllNodes(hasText("65%")).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun initialHomeExpandsAgentWithOneUpSwipe() {
        composeRule.setContent {
            SkyCastTheme {
                SkyCastNavHost(
                    result = cachedResult(),
                    onRetry = {},
                    onOpenSource = {},
                )
            }
        }

        composeRule.onNodeWithText("65%").assertIsDisplayed()
        assertTrue(
            composeRule.onAllNodes(hasTestTag("agent-jump-bottom")).fetchSemanticsNodes().isEmpty(),
        )
        composeRule.onNodeWithTag("sun-path-visualization").performTouchInput { swipeUp() }
        assertTrue(composeRule.onAllNodes(hasText("65%")).fetchSemanticsNodes().isEmpty())
        assertTrue(
            composeRule.onAllNodes(hasTestTag("agent-jump-bottom")).fetchSemanticsNodes().isEmpty(),
        )
        composeRule.onNodeWithTag("agent-input").assertIsDisplayed()
    }

    @Test
    fun conversationNeedsTwoBoundaryPullsBeforeExpandingHero() {
        composeRule.setContent {
            SkyCastTheme {
                SkyCastNavHost(
                    result = cachedResult(),
                    onRetry = {},
                    onOpenSource = {},
                    agentState = AgentUiState(revealedModules = setOf(AgentModule.MAP)),
                )
            }
        }

        val conversation = composeRule.onNodeWithTag("agent-conversation-scroll")
        conversation.performTouchInput { swipeDown() }
        assertTrue(composeRule.onAllNodes(hasText("65%")).fetchSemanticsNodes().isEmpty())
        conversation.performTouchInput { swipeDown() }
        composeRule.onNodeWithText("65%").assertIsDisplayed()
    }

    @Test
    fun conversationBottomNeverCollapsesAgentAndProvidesJumpAction() {
        val messages = buildList {
            add(AgentUiState().messages.single())
            repeat(12) { index ->
                add(
                    AgentMessage(
                        id = (index + 1).toLong(),
                        role = if (index % 2 == 0) AgentMessageRole.USER else AgentMessageRole.ASSISTANT,
                        content = if (index == 11) {
                            "这是最后一条对话，用来确认底部手势不会收起 Agent。"
                        } else {
                            "第 ${index + 1} 条晚霞拍摄建议，包含时间、云量和机位说明。"
                        },
                    ),
                )
            }
        }
        composeRule.setContent {
            SkyCastTheme {
                SkyCastNavHost(
                    result = cachedResult(),
                    onRetry = {},
                    onOpenSource = {},
                    agentState = AgentUiState(messages = messages),
                )
            }
        }

        val conversation = composeRule.onNodeWithTag("agent-conversation-scroll")
        conversation.performScrollToNode(hasText("这是最后一条对话", substring = true))
        conversation.performTouchInput { swipeUp() }
        conversation.performTouchInput { swipeUp() }
        assertTrue(composeRule.onAllNodes(hasText("65%")).fetchSemanticsNodes().isEmpty())

        conversation.performTouchInput { swipeDown() }
        composeRule.onNodeWithTag("agent-jump-bottom").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("这是最后一条对话", substring = true).assertIsDisplayed()
    }

    @Test
    fun newConversationActionLivesBesideComposerAndClearsConversation() {
        var clearCount = 0
        composeRule.setContent {
            SkyCastTheme {
                SkyCastNavHost(
                    result = cachedResult(),
                    onRetry = {},
                    onOpenSource = {},
                    agentState = AgentUiState(
                        messages = AgentUiState().messages + AgentMessage(
                            id = 1,
                            role = AgentMessageRole.USER,
                            content = "今天值得拍吗？",
                        ),
                    ),
                    onClearConversation = { clearCount += 1 },
                )
            }
        }

        composeRule.onNodeWithTag("agent-new-conversation").assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(1, clearCount) }
    }

    @Test
    fun missingOpportunityShowsRecoverableState() {
        composeRule.setContent {
            SkyCastTheme {
                OpportunityDetailScreen(
                    result = cachedResult(),
                    opportunity = null,
                    onBack = {},
                    onRetry = {},
                    onOpenSource = {},
                )
            }
        }

        composeRule.onNodeWithText("评估不存在").assertIsDisplayed()
        composeRule.onNodeWithText("返回机会列表").assertIsDisplayed()
    }

    @Test
    fun failedFeedbackKeepsInputAndOffersRetry() {
        val actions = mutableListOf<FeedbackAction>()
        composeRule.setContent {
            SkyCastTheme {
                FeedbackSection(
                    state = FeedbackUiState(
                        sceneId = "wuhan-sunset-2026-08-26",
                        clientFeedbackId = "5215a6f3-bace-45df-ae86-9de854f6fc64",
                        formVisible = true,
                        outcome = SunsetOutcome.VIVID,
                        shootingQuality = 5,
                        notes = "东湖边明显染色",
                        submissionStatus = FeedbackSubmissionStatus.Error(
                            "提交超时，内容已保留，请重新提交。",
                        ),
                    ),
                    onAction = { actions += it },
                )
            }
        }

        composeRule.onNodeWithText("记录晚霞实况").assertIsDisplayed()
        composeRule.onNodeWithText("东湖边明显染色").assertIsDisplayed()
        composeRule.onNodeWithText("提交超时，内容已保留，请重新提交。").assertIsDisplayed()
        composeRule
            .onNode(hasText("重新提交") and hasClickAction())
            .assertIsEnabled()
            .performClick()
        composeRule.runOnIdle {
            assertTrue(actions.contains(FeedbackAction.Submit))
        }
    }

    private fun cachedResult(): OpportunityResult = OpportunityResult(
        response = OpportunitiesResponse(
            city = City(
                id = "wuhan",
                name = "武汉",
                latitude = 30.5928,
                longitude = 114.3055,
                timezone = "Asia/Shanghai",
            ),
            sceneType = "sunset",
            mode = "live",
            generatedAt = "2026-08-26T09:00:00Z",
            opportunities = listOf(
                SunsetOpportunity(
                    sceneId = "wuhan-sunset-2026-08-26",
                    date = "2026-08-26",
                    sunset = "2026-08-26T18:48:00+08:00",
                    coloringWindowStart = "2026-08-26T18:28:00+08:00",
                    coloringWindowEnd = "2026-08-26T19:18:00+08:00",
                    score = 65,
                    baselineProbability = 0.65,
                    probabilityStatus = "uncalibrated_baseline",
                    confidence = "medium",
                    recommendation = "watch",
                    summary = "存在拍摄机会，但仍有不确定性。",
                    factors = listOf(
                        AssessmentFactor(
                            code = "cloud",
                            label = "云层配置",
                            value = 67.0,
                            unit = "%",
                            contribution = 18.0,
                            effect = "favorable",
                            explanation = "中高云适中，有利于染色。",
                        ),
                        AssessmentFactor(
                            code = "precipitation",
                            label = "降水概率",
                            value = 22.0,
                            unit = "%",
                            contribution = -8.0,
                            effect = "unfavorable",
                            explanation = "降水会降低拍摄稳定性。",
                        ),
                    ),
                    sources = listOf(
                        SourceReference(
                            sourceId = "skycast:test",
                            sourceUrl = "https://example.com/weather",
                            sampledAt = "2026-08-26T18:00:00+08:00",
                            retrievedAt = "2026-08-26T09:00:00Z",
                        ),
                    ),
                    modelVersion = "sunset-rules-wuhan-v0.1.0",
                ),
            ),
        ),
        source = OpportunityDataSource.CACHE,
        cachedAtEpochMillis = 1_787_698_800_000L,
    )
}
