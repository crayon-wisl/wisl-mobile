package com.crayon.wisl.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.crayon.wisl.R
import com.crayon.wisl.ui.theme.Black
import com.crayon.wisl.ui.theme.Dark_Navy_01
import com.crayon.wisl.ui.theme.Gray_01
import com.crayon.wisl.ui.theme.LLightGray
import com.crayon.wisl.ui.theme.Main_Navy
import com.crayon.wisl.ui.theme.Red
import com.crayon.wisl.ui.theme.White
import kotlin.math.max

// ──────────────────────────────────────────────────────────────────────────────
// 데이터 모델
// ──────────────────────────────────────────────────────────────────────────────

data class CheckoutSummary(
    val projectTitle: String,
    val author: String,
    val thumbnailRes: Int,
    val raisedAmount: String,   // "25,746,400원"
    val progressText: String,   // "65%"
)

data class SupporterInfo(
    val nickname: String,
    val email: String
)

data class ShippingInfo(
    val receiver: String,
    val address: String,
    val phone: String
)

data class RewardSelectionv2(
    val optionTitle: String,
    val items: List<String>,
    val price: Int,
    val qty: Int
)

// ──────────────────────────────────────────────────────────────────────────────
// 화면
// ──────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FundingCheckoutScreen(
    navController: NavController,
    summary: CheckoutSummary = CheckoutSummary(
        projectTitle = "코딩으로 배우는 창의력",
        author = "(주) IOI",
        thumbnailRes = R.drawable.mi,
        raisedAmount = "2,800,000",
        progressText = "56%"
    ),
    selection: RewardSelectionv2 = RewardSelectionv2(
        optionTitle = "코딩 교구 프로그램",
        items = listOf("먼저 사용", "얼리"),
        price = 26_500,
        qty = 1
    ),
    supporterInfo: SupporterInfo = SupporterInfo(
        nickname = "(주) IOI",
        email = "sieun4449@gmail.com"
    ),
    shippingInfo: ShippingInfo = ShippingInfo(
        receiver = "홍시은",
        address = "경상북도 구미시 인동동",
        phone = "010-9999-9999"
    ),
    expectedDateText: String = "2025.11.05",
    onEditShipping: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {},
    onOpenNotice: () -> Unit = {},
    onSubmit: () -> Unit = {}
) {
    var agreePrivacy by remember { mutableStateOf(false) }
    var agreeNotice by remember { mutableStateOf(false) }
    val totalPrice = selection.price * max(1, selection.qty)

    // ▼ 모든 행에 동일하게 적용할 라벨열 최대 폭(픽셀)을 수집/적용
    val labelMaxWidthPx = remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val labelWidthDp = with(density) { labelMaxWidthPx.intValue.toDp() }

    Scaffold(
        containerColor = White,
        bottomBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(White)
                    .navigationBarsPadding()
            ) {
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFF4F4F4))
                // 합계 + 동의
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("최종 후원 금액", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Black,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 14.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            ))
                        Row(verticalAlignment = Alignment.CenterVertically){
                            Text(
                                "%,d".format(totalPrice),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Red,
                                style = TextStyle(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    lineHeight = 16.sp,
                                    lineHeightStyle = LineHeightStyle(
                                        alignment = LineHeightStyle.Alignment.Center,
                                        trim = LineHeightStyle.Trim.Both
                                    )
                                )
                            )
                            Text("원", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Black,
                                style = TextStyle(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    lineHeight = 15.sp,
                                    lineHeightStyle = LineHeightStyle(
                                        alignment = LineHeightStyle.Alignment.Center,
                                        trim = LineHeightStyle.Trim.Both
                                    )
                                ))
                        }

                    }
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(),
                        verticalArrangement = Arrangement.spacedBy(0.dp) // ← 간격 조절은 여기서
                    ) {
                        CheckoutAgreeRow(
                            checked = agreePrivacy,
                            onCheckedChange = { agreePrivacy = it },
                            text = "개인정보 제 3자 제공 동의",
                            actionText = "내용 보기",
                            onActionClick = onOpenPrivacy
                        )
                        CheckoutAgreeRow(
                            checked = agreeNotice,
                            onCheckedChange = { agreeNotice = it },
                            text = "후원 유의사항 확인",
                            actionText = "내용 보기",
                            onActionClick = onOpenNotice
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(thickness = (0.5).dp, color = Dark_Navy_01)
                // CTA
                Button(
                    onClick = {
                        // 필요한 로직 (예: 서버에 요청 보내기 등)
                        navController.popBackStack()  // ← 바로 뒤로가기
                    },
                    enabled = agreePrivacy && agreeNotice,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(7.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Main_Navy,
                        contentColor = White,
                        disabledContainerColor = Main_Navy.copy(alpha = 0.35f),
                        disabledContentColor = White
                    )
                ) {
                    Text("후원하기", fontSize = 18.sp, fontWeight = FontWeight.Medium,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 18.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        ))
                }
            }
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .background(White)
                .verticalScroll(rememberScrollState())
        ) {
            // 상단 프로젝트 카드
            ProjectSummaryCard(summary)

            Spacer(Modifier.height(16.dp))

            // 선물 정보
            SectionTitle("선물 정보")
            RoundedSection {
                CheckoutRowLabelValue(
                    label = "선물 구성",
                    labelWidth = labelWidthDp,
                    onLabelMeasured = { w -> if (w > labelMaxWidthPx.intValue) labelMaxWidthPx.intValue = w },
                    valueAlignByBaseline = false
                ) {
                    Column {
                        Text(
                            selection.optionTitle,
                            color = Dark_Navy_01,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 12.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                        selection.items.forEach {
                            Text(
                                "• $it",
                                color = Gray_01,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                style = TextStyle(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    lineHeight = 10.sp,
                                    lineHeightStyle = LineHeightStyle(
                                        alignment = LineHeightStyle.Alignment.Center,
                                        trim = LineHeightStyle.Trim.Both
                                    )
                                )
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                CheckoutRowLabelValue(
                    label = "선물 금액",
                    labelWidth = labelWidthDp,
                    onLabelMeasured = { w -> if (w > labelMaxWidthPx.intValue) labelMaxWidthPx.intValue = w }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "%,d원".format(selection.price),
                            fontSize = 10.sp,
                            color = Gray_01,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 10.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            )
                        )
                        Spacer(Modifier.weight(1f))
                        CapsuleHint(text = expectedDateText)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // 후원자 정보
            SectionTitle("후원자 정보")
            RoundedSection {
                CheckoutRowLabelValue(
                    label = "닉네임",
                    labelWidth = labelWidthDp,
                    onLabelMeasured = { w -> if (w > labelMaxWidthPx.intValue) labelMaxWidthPx.intValue = w }
                ) {
                    Text(supporterInfo.nickname, color = Gray_01, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 10.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        ))
                }
                Spacer(Modifier.height(10.dp))
                CheckoutRowLabelValue(
                    label = "이메일",
                    labelWidth = labelWidthDp,
                    onLabelMeasured = { w -> if (w > labelMaxWidthPx.intValue) labelMaxWidthPx.intValue = w }
                ) {
                    Text(supporterInfo.email, color = Gray_01, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 10.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        ))
                }
            }

            Spacer(Modifier.height(16.dp))

            // 배송지
            SectionTitle("배송지")
            RoundedSection {
                // 편집 아이콘은 우측 상단
                Box(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth()) {
                        CheckoutRowLabelValue(
                            label = "받는 사람",
                            labelWidth = labelWidthDp,
                            onLabelMeasured = { w -> if (w > labelMaxWidthPx.intValue) labelMaxWidthPx.intValue = w }
                        ) { Text(shippingInfo.receiver, color = Gray_01, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 10.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            )) }

                        Spacer(Modifier.height(10.dp))

                        CheckoutRowLabelValue(
                            label = "주소",
                            labelWidth = labelWidthDp,
                            onLabelMeasured = { w -> if (w > labelMaxWidthPx.intValue) labelMaxWidthPx.intValue = w }
                        ) { Text(shippingInfo.address, color = Gray_01, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 10.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            )) }

                        Spacer(Modifier.height(10.dp))

                        CheckoutRowLabelValue(
                            label = "휴대폰 번호",
                            labelWidth = labelWidthDp,
                            onLabelMeasured = { w -> if (w > labelMaxWidthPx.intValue) labelMaxWidthPx.intValue = w }
                        ) { Text(shippingInfo.phone, color = Gray_01, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                            style = TextStyle(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 10.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            )) }
                    }

                    androidx.compose.material3.Icon(
                        painter = painterResource(R.drawable.ic_edit_pencil),
                        contentDescription = "수정",
                        tint = Main_Navy,
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.TopEnd)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onEditShipping() }
                    )
                }
            }

            Spacer(Modifier.height(16.dp + 84.dp)) // 바텀 영역 여유
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// 컴포넌트
// ──────────────────────────────────────────────────────────────────────────────

@Composable
private fun ProjectSummaryCard(summary: CheckoutSummary) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        shadowElevation = 8.dp,
        color = White,
        modifier = Modifier
            .padding(horizontal = 18.dp)
            .fillMaxWidth()
    ) {
        Row(
            Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(summary.thumbnailRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(55.dp)
                    .clip(RectangleShape)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    summary.author,
                    color = Dark_Navy_01,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                        lineHeight = 10.sp,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    )
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    summary.projectTitle,
                    color = Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                        lineHeight = 16.sp,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        )
                    )
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        summary.raisedAmount,
                        color = Dark_Navy_01,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 13.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        summary.progressText,
                        color = Red,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeight = 13.sp,
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = Black,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        modifier = Modifier.padding(horizontal = 18.dp),
        style = TextStyle(
            platformStyle = PlatformTextStyle(includeFontPadding = false),
            lineHeight = 14.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both
            )
        )
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun RoundedSection(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier
            .padding(horizontal = 18.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = LLightGray,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(Modifier.padding(horizontal = 11.dp, vertical = 10.dp), content = content)
    }
}

/**
 * 공통 라벨-값 행
 * @param labelWidth 외부에서 전달받은 공통 라벨 폭(Dp)
 * @param onLabelMeasured 첫 렌더 시 라벨 실제 폭(px)를 콜백으로 전달 → 최댓값을 상위에서 모아 labelWidth로 재사용
 */

@Composable
private fun CheckoutRowLabelValue(
    label: String,
    labelWidth: Dp,
    onLabelMeasured: (Int) -> Unit,
    valueAlignByBaseline: Boolean = true,          // 추가: 값도 베이스라인 정렬할지
    value: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        val labelMod = if (labelWidth > 0.dp) Modifier.width(labelWidth) else Modifier.wrapContentWidth()

        // 라벨은 항상 첫 베이스라인에 맞춤
        Box(modifier = labelMod.alignBy(FirstBaseline)) {
            Text(
                text = label,
                color = Black,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.onGloballyPositioned { coords ->
                    onLabelMeasured(coords.size.width)
                },
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 12.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )
        }

        Spacer(Modifier.width(13.dp))

        // 값 영역: Text 하나면 베이스라인에 정렬, 복합 레이아웃이면 Top 정렬
        val valueBoxMod =
            if (valueAlignByBaseline) Modifier.weight(1f).alignBy(FirstBaseline)
            else Modifier.weight(1f)

        Row(modifier = valueBoxMod, content = value)
    }
}


@Composable
private fun CapsuleHint(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "예상 전달일",
                color = Dark_Navy_01,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 9.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text,
                color = Red,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 9.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                )
            )
        }
    }
}

@Composable
private fun CheckoutAgreeRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    actionText: String,
    onActionClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlwaysVisibleCheckbox(checked, onCheckedChange)
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            color = Dark_Navy_01,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f).clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onCheckedChange(!checked) },
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeight = 12.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )
        )
        Text(
            actionText,
            color = Dark_Navy_01,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            textDecoration = TextDecoration.Underline,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeight = 1.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            ),
            modifier = Modifier
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onActionClick() }
                .padding(6.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompactCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    CompositionLocalProvider(
        LocalMinimumInteractiveComponentEnforcement provides false
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.size(20.dp), // 작게 줄이기
            colors = CheckboxDefaults.colors(
                checkedColor = Main_Navy,
                checkmarkColor = White
            )
        )
    }
}

@Composable
fun AlwaysVisibleCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (checked) Main_Navy else Gray_01
    val backgroundColor = if (checked) Main_Navy else Color.Transparent
    val checkColor = if (checked) White else Gray_01

    Box(
        modifier = modifier
            .size(20.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(backgroundColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(3.dp))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        // 체크 아이콘 항상 표시 (checked가 false일 때는 흐리게)
        Icon(
            painter = painterResource(R.drawable.ic_check), // 체크 아이콘 리소스 필요
            contentDescription = null,
            tint = checkColor,
            modifier = Modifier.size(12.dp)
        )
    }
}
