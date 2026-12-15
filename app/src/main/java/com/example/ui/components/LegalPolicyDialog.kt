package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme

private data class LegalPolicySection(
    val icon: ImageVector,
    val accent: Color,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String
)

/**
 * Visually rich, illustrated Privacy Policy & Terms of Use modal dialog.
 * Features custom vector artwork matching the topic and neatly organized
 * visual section cards (works identically in Dark & Light modes and Arabic RTL / English LTR).
 */
@Composable
fun IllustratedLegalPolicyDialog(
    isTerms: Boolean,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val isAr = strings.isArabic

    val primaryAccent = if (isTerms) CyberViolet else EmeraldPulse
    val secondaryAccent = if (isTerms) ElectricCyan else Color(0xFF00B4D8)

    val sections = if (isTerms) {
        listOf(
            LegalPolicySection(
                icon = Icons.Rounded.VerifiedUser,
                accent = CyberViolet,
                titleAr = "بيئة لاعبين عادلة ومحترمة",
                titleEn = "Fair & Respectful Gaming Community",
                bodyAr = "باستخدامك لتطبيق ZAVIO، تلتزم بمشاركة مراجعات حقيقية ومحتوى محترم خالٍ من الإساءة أو الروابط الضارة للحفاظ على مجتمع آمن للجميع.",
                bodyEn = "By using ZAVIO, you agree to share genuine game reviews and respectful posts free of abuse or harmful links to keep the community welcoming."
            ),
            LegalPolicySection(
                icon = Icons.Rounded.Groups,
                accent = ElectricCyan,
                titleAr = "شروط التداول وبيع الحسابات",
                titleEn = "Account Trading & Marketplace Rules",
                bodyAr = "يوفّر التطبيق مساحة آمنة ومنظمة للتواصل وطلب الوساطة الرسمية لحماية حقوق البائع والمشتري، مع منع أي عروض وهمية أو احتيالية.",
                bodyEn = "ZAVIO provides an organized space with official mediator requests to protect buyers and sellers; misleading or fraudulent listings are strictly prohibited."
            ),
            LegalPolicySection(
                icon = Icons.Rounded.Public,
                accent = SunsetAmber,
                titleAr = "الروابط الرسمية والملكية الفكرية",
                titleEn = "Official Links & Intellectual Property",
                bodyAr = "جميع روابط التنزيل والمتاجر والأسعار يتم توجيهها لمصادر رسمية، وتبقى العلامات التجارية والصور الخاصة بالألعاب ملكاً لمطوريها الأصليين.",
                bodyEn = "Download links point to verified official stores, and all game trademarks and artwork remain the property of their respective publishers."
            ),
            LegalPolicySection(
                icon = Icons.Rounded.Gavel,
                accent = NeonRose,
                titleAr = "مسؤولية الاستخدام والتحديثات",
                titleEn = "Account Responsibility & Updates",
                bodyAr = "تتحمل مسؤولية الحفاظ على بيانات حسابك، وقد نقوم بتحديث هذه الشروط دورياً لتحسين الأمان وتجربة اللاعبين داخل التطبيق.",
                bodyEn = "You are responsible for safeguarding your account credentials. We may refine these terms periodically to strengthen security and user experience."
            )
        )
    } else {
        listOf(
            LegalPolicySection(
                icon = Icons.Rounded.AccountCircle,
                accent = EmeraldPulse,
                titleAr = "البيانات التي نجمعها فقط عند الحاجة",
                titleEn = "Minimal Essential Profile Data",
                bodyAr = "نحفظ فقط بيانات ملفك الأساسي مثل الاسم والصورة الشخصية والألعاب المفضلة والمنشورات لتخصيص تجربتك ومزامنتها عبر أجهزتك.",
                bodyEn = "We store only essential profile details—display name, avatar, favorite games, and posts—to personalize and sync your experience across devices."
            ),
            LegalPolicySection(
                icon = Icons.Rounded.Lock,
                accent = ElectricCyan,
                titleAr = "حماية التشفير وخصوصية المحادثات",
                titleEn = "Encrypted Storage & Private Chats",
                bodyAr = "يتم تأمين بياناتك السحابية بقواعد وصول صارمة، وتبقى بيانات التواصل الخاصة ومحادثات الدعم والوساطة محمية ولا تُعرض للعامة.",
                bodyEn = "Cloud records are protected with strict access rules. Private contact details, support threads, and trade chats are never exposed publicly."
            ),
            LegalPolicySection(
                icon = Icons.Rounded.Shield,
                accent = CyberViolet,
                titleAr = "لا بيع لبياناتك أبداً",
                titleEn = "Zero Third-Party Data Selling",
                bodyAr = "نحن نحترم خصوصيتك بالكامل؛ لا نقوم ببيع أو مشاركة بياناتك الشخصية مع أي جهات إعلانية خارجية، وتُستخدم فقط لتشغيل ميزات التطبيق.",
                bodyEn = "We never sell or rent your personal data to external advertisers. Information is used strictly to power ZAVIO's features and discovery tools."
            ),
            LegalPolicySection(
                icon = Icons.Rounded.Security,
                accent = SunsetAmber,
                titleAr = "تحكم كامل في حسابك ومحتواك",
                titleEn = "Full Control Over Your Account",
                bodyAr = "يمكنك تعديل ملفك الشخصي أو حذف منشوراتك أو التواصل مع المطور الرسمي في أي وقت للاستفسار أو إدارة بياناتك بسهولة.",
                bodyEn = "You can update your profile, delete your posts, or contact the official developer anytime to manage your information with full transparency."
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .heightIn(max = 680.dp)
                .testTag(if (isTerms) "illustrated_terms_dialog" else "illustrated_privacy_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = palette.surfaceCard,
            border = BorderStroke(1.dp, primaryAccent.copy(alpha = if (palette.isDark) 0.42f else 0.30f)),
            shadowElevation = 18.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // 1. Custom Illustrated Visual Header Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    primaryAccent.copy(alpha = if (palette.isDark) 0.24f else 0.14f),
                                    secondaryAccent.copy(alpha = if (palette.isDark) 0.16f else 0.09f),
                                    palette.surfaceCard
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.surfaceElevated.copy(alpha = 0.78f))
                            .testTag("legal_dialog_close_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LegalPolicyIllustrationArtwork(
                            isTerms = isTerms,
                            primaryAccent = primaryAccent,
                            secondaryAccent = secondaryAccent,
                            modifier = Modifier.size(92.dp)
                        )

                        Text(
                            text = if (isTerms) strings.termsLinkText else strings.privacyLinkText,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.3).sp
                            ),
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            shape = CircleShape,
                            color = primaryAccent.copy(alpha = 0.16f),
                            border = BorderStroke(0.75.dp, primaryAccent.copy(alpha = 0.38f))
                        ) {
                            Text(
                                text = if (isAr) {
                                    if (isTerms) "إرشادات واضحة لتجربة لعب آمنة" else "خصوصيتك وأمان بياناتك أولوية قصوى"
                                } else {
                                    if (isTerms) "Clear guidelines for a safe gaming hub" else "Your privacy and data safety come first"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = primaryAccent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // 2. Structured Scrollable Section Cards
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    sections.forEach { section ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surfaceElevated.copy(alpha = if (palette.isDark) 0.72f else 0.85f),
                            border = BorderStroke(0.75.dp, section.accent.copy(alpha = 0.24f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(section.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = null,
                                        tint = section.accent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isAr) section.titleAr else section.titleEn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = if (isAr) section.bodyAr else section.bodyEn,
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Footer trust note
                    Text(
                        text = if (isAr) {
                            "ZAVIO • آخر تحديث 2026 • جميع الحقوق محفوظة للمطور الرسمي"
                        } else {
                            "ZAVIO • Updated 2026 • All rights reserved to the Official Developer"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 2.dp)
                    )
                }

                // 3. Clean Primary Action Footer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("legal_dialog_accept_btn")
                    ) {
                        Text(
                            text = if (isAr) "فهمت، إغلاق" else "Got It",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Custom Canvas vector artwork for Legal Modals:
 * - Privacy: Concentric glowing security aura + geometric shield + keyhole lock
 * - Terms: Layered verified document card + golden seal checkmark + decorative orbital dots
 */
@Composable
private fun LegalPolicyIllustrationArtwork(
    isTerms: Boolean,
    primaryAccent: Color,
    secondaryAccent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        // Soft glowing concentric aura rings
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryAccent.copy(alpha = 0.34f),
                    secondaryAccent.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = w * 0.50f
            ),
            radius = w * 0.50f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = primaryAccent.copy(alpha = 0.25f),
            radius = w * 0.42f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.018f)
        )
        drawCircle(
            color = secondaryAccent.copy(alpha = 0.22f),
            radius = w * 0.33f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.015f)
        )

        // Decorative floating constellation dots
        drawCircle(color = secondaryAccent, radius = w * 0.032f, center = Offset(w * 0.14f, h * 0.26f))
        drawCircle(color = SunsetAmber, radius = w * 0.025f, center = Offset(w * 0.86f, h * 0.24f))
        drawCircle(color = primaryAccent, radius = w * 0.024f, center = Offset(w * 0.84f, h * 0.78f))
        drawCircle(color = secondaryAccent.copy(alpha = 0.7f), radius = w * 0.020f, center = Offset(w * 0.18f, h * 0.76f))

        if (!isTerms) {
            // PRIVACY ILLUSTRATION: Protective geometric shield + padlock
            val shieldPath = Path().apply {
                moveTo(cx, h * 0.16f)
                lineTo(w * 0.76f, h * 0.27f)
                lineTo(w * 0.76f, h * 0.53f)
                cubicTo(w * 0.76f, h * 0.70f, w * 0.62f, h * 0.80f, cx, h * 0.86f)
                cubicTo(w * 0.38f, h * 0.80f, w * 0.24f, h * 0.70f, w * 0.24f, h * 0.53f)
                lineTo(w * 0.24f, h * 0.27f)
                close()
            }
            drawPath(
                path = shieldPath,
                brush = Brush.linearGradient(
                    colors = listOf(primaryAccent, secondaryAccent),
                    start = Offset(w * 0.24f, h * 0.16f),
                    end = Offset(w * 0.76f, h * 0.86f)
                )
            )
            drawPath(
                path = shieldPath,
                color = Color.White.copy(alpha = 0.65f),
                style = Stroke(width = w * 0.024f, join = StrokeJoin.Round)
            )

            // Padlock shackle inside shield
            val shacklePath = Path().apply {
                moveTo(w * 0.41f, h * 0.49f)
                lineTo(w * 0.41f, h * 0.42f)
                cubicTo(w * 0.41f, h * 0.33f, w * 0.59f, h * 0.33f, w * 0.59f, h * 0.42f)
                lineTo(w * 0.59f, h * 0.49f)
            }
            drawPath(
                path = shacklePath,
                color = Color.White,
                style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
            )
            // Padlock body
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.36f, h * 0.48f),
                size = Size(w * 0.28f, h * 0.21f),
                cornerRadius = CornerRadius(w * 0.055f, w * 0.055f)
            )
            // Keyhole dot
            drawCircle(
                color = primaryAccent,
                radius = w * 0.032f,
                center = Offset(cx, h * 0.57f)
            )
            drawLine(
                color = primaryAccent,
                start = Offset(cx, h * 0.58f),
                end = Offset(cx, h * 0.64f),
                strokeWidth = w * 0.032f,
                cap = StrokeCap.Round
            )
        } else {
            // TERMS ILLUSTRATION: Sleek verified document sheet + badge checkmark
            // Back shadow page
            drawRoundRect(
                color = secondaryAccent.copy(alpha = 0.45f),
                topLeft = Offset(w * 0.27f, h * 0.19f),
                size = Size(w * 0.48f, h * 0.60f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
            // Foreground gradient document
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(primaryAccent, secondaryAccent),
                    start = Offset(w * 0.22f, h * 0.22f),
                    end = Offset(w * 0.74f, h * 0.82f)
                ),
                topLeft = Offset(w * 0.22f, h * 0.23f),
                size = Size(w * 0.48f, h * 0.60f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.6f),
                topLeft = Offset(w * 0.22f, h * 0.23f),
                size = Size(w * 0.48f, h * 0.60f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
                style = Stroke(width = w * 0.022f)
            )
            // Document text lines
            drawLine(
                color = Color.White.copy(alpha = 0.92f),
                start = Offset(w * 0.31f, h * 0.37f),
                end = Offset(w * 0.60f, h * 0.37f),
                strokeWidth = w * 0.038f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.78f),
                start = Offset(w * 0.31f, h * 0.48f),
                end = Offset(w * 0.56f, h * 0.48f),
                strokeWidth = w * 0.034f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.65f),
                start = Offset(w * 0.31f, h * 0.59f),
                end = Offset(w * 0.49f, h * 0.59f),
                strokeWidth = w * 0.034f,
                cap = StrokeCap.Round
            )

            // Bottom-right verified seal badge
            val sealCenter = Offset(w * 0.67f, h * 0.69f)
            drawCircle(
                color = EmeraldPulse,
                radius = w * 0.145f,
                center = sealCenter
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.145f,
                center = sealCenter,
                style = Stroke(width = w * 0.024f)
            )
            val checkPath = Path().apply {
                moveTo(w * 0.605f, h * 0.69f)
                lineTo(w * 0.652f, h * 0.738f)
                lineTo(w * 0.742f, h * 0.646f)
            }
            drawPath(
                path = checkPath,
                color = Color.White,
                style = Stroke(width = w * 0.038f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
