package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.ZavioTheme

private data class LegalPolicySection(
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String
)

/**
 * Compact, clean plain-text legal policy dialog for Terms of Use & Privacy Policy.
 * Displays a small side icon beside the title (no oversized header banner) and
 * neatly structured text sections separated by light dividers.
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
    val headerIcon = if (isTerms) Icons.Rounded.Gavel else Icons.Rounded.Shield

    val sections = if (isTerms) {
        listOf(
            LegalPolicySection(
                titleAr = "1. بيئة لاعبين عادلة ومحترمة",
                titleEn = "1. Fair & Respectful Community",
                bodyAr = "باستخدامك للتطبيق، تلتزم بمشاركة مراجعات حقيقية ومحتوى محترم خالٍ من الإساءة أو الروابط الضارة.",
                bodyEn = "By using the app, you agree to share genuine reviews and respectful content free of abuse or harmful links."
            ),
            LegalPolicySection(
                titleAr = "2. التداول وطلب الوساطة",
                titleEn = "2. Trading & Official Escrow",
                bodyAr = "يوفر التطبيق مساحة منظمة للتواصل وطلب الوساطة الرسمية لحماية البائع والمشتري، وتُمنع أي عروض وهمية.",
                bodyEn = "The app provides organized trade chats and official mediator requests to protect buyers and sellers; misleading offers are prohibited."
            ),
            LegalPolicySection(
                titleAr = "3. الروابط الرسمية والملكية الفكرية",
                titleEn = "3. Official Links & Trademarks",
                bodyAr = "روابط التنزيل والمتاجر تشير إلى المصادر الرسمية، وتبقى العلامات التجارية والصور ملكاً لمطوريها الأصليين.",
                bodyEn = "Store and download links point to official sources, and all game trademarks and artwork belong to their respective publishers."
            ),
            LegalPolicySection(
                titleAr = "4. مسؤولية الحساب والتحديثات",
                titleEn = "4. Account Responsibility",
                bodyAr = "تتحمل مسؤولية الحفاظ على أمان حسابك، وقد نُحدّث هذه الشروط دورياً لتحسين الأمان وتجربة الاستخدام.",
                bodyEn = "You are responsible for safeguarding your account, and these terms may be updated periodically to strengthen security."
            )
        )
    } else {
        listOf(
            LegalPolicySection(
                titleAr = "1. البيانات الأساسية فقط",
                titleEn = "1. Essential Profile Data Only",
                bodyAr = "نحفظ فقط بيانات ملفك الأساسية مثل الاسم والصورة الشخصية والألعاب المفضلة والمنشورات لتشغيل تجربتك ومزامنتها.",
                bodyEn = "We store only essential profile details—display name, avatar, favorite games, and posts—to power and sync your experience."
            ),
            LegalPolicySection(
                titleAr = "2. حماية المحادثات والخصوصية",
                titleEn = "2. Protected Chats & Cloud Security",
                bodyAr = "بياناتك السحابية محمية بقواعد وصول صارمة، وتبقى بيانات التواصل الخاصة ومحادثات الدعم والوساطة غير متاحة للعامة.",
                bodyEn = "Cloud records are secured by strict access rules, and private contact info, support threads, and trade chats remain private."
            ),
            LegalPolicySection(
                titleAr = "3. عدم بيع البيانات نهائياً",
                titleEn = "3. No Third-Party Data Selling",
                bodyAr = "لا نقوم ببيع أو مشاركة بياناتك الشخصية مع أي جهات إعلانية خارجية، وتُستخدم فقط لتشغيل ميزات التطبيق.",
                bodyEn = "We never sell or share your personal data with external advertisers; data is used strictly to operate app features."
            ),
            LegalPolicySection(
                titleAr = "4. التحكم الكامل في حسابك",
                titleEn = "4. Full Control Over Your Account",
                bodyAr = "يمكنك تعديل ملفك الشخصي أو حذف منشوراتك أو التواصل مع المطور الرسمي في أي وقت لإدارة بياناتك.",
                bodyEn = "You can edit your profile, delete posts, or contact the official developer anytime to manage your information."
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 420.dp)
                .heightIn(max = 520.dp)
                .testTag(if (isTerms) "illustrated_terms_dialog" else "illustrated_privacy_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = palette.surfaceCard,
            border = BorderStroke(0.85.dp, palette.borderDim),
            shadowElevation = 14.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Compact plain header: small side icon + title + close icon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = headerIcon,
                        contentDescription = null,
                        tint = primaryAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (isTerms) strings.termsLinkText else strings.privacyLinkText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("legal_dialog_close_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

                // Clean organized plain-text body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    sections.forEachIndexed { index, section ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                        if (index < sections.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = palette.borderDim.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Text(
                        text = if (isAr) "آخر تحديث 2026" else "Last updated 2026",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary.copy(alpha = 0.75f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("legal_dialog_accept_btn")
                    ) {
                        Text(
                            text = if (isAr) "إغلاق" else "Close",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = primaryAccent
                        )
                    }
                }
            }
        }
    }
}
