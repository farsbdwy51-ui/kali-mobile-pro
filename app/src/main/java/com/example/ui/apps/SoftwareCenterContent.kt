package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.L10n
import com.example.kali.AppLanguage
import com.example.kali.KaliSoftwareCatalog
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KaliAmber
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliBorder
import com.example.ui.theme.KaliCrimson
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliObsidian
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceElevated
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliTextSecondary

@Composable
fun SoftwareCenterWindowContent(
    language: AppLanguage,
    installedPackages: Set<String>,
    installingPackage: String?,
    statusMessage: String?,
    repoHealthMessage: String?,
    freeStorageGb: Float,
    isArm64Host: Boolean,
    onCheckRepo: () -> Unit,
    onInstall: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }

    val categories = listOf("ALL", "Desktop", "Internet", "Development", "Multimedia", "Office", "Security", "System")
    val filtered = remember(searchQuery, selectedCategory) {
        KaliSoftwareCatalog.curatedArm64Packages.filter { pkg ->
            val matchCat = selectedCategory == "ALL" || pkg.categoryEn.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val matchQ = q.isEmpty() || pkg.name.contains(q) ||
                pkg.descriptionEn.lowercase().contains(q) ||
                pkg.descriptionAr.contains(q)
            matchCat && matchQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = L10n.pick(language, "متجر برامج Kali ARM64 الرسمي", "Kali Official ARM64 Software Center"),
                    color = KaliCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Repo: ${KaliSoftwareCatalog.OFFICIAL_REPO_URL} • Free: %.1f GB • ARM64=${isArm64Host}".format(freeStorageGb),
                    color = KaliTextSecondary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp
                )
            }
            OutlinedButton(
                onClick = onCheckRepo,
                modifier = Modifier.testTag("software_repo_update_button")
            ) {
                Text(L10n.pick(language, "تحديث المستودع", "apt update"))
            }
        }

        if (!repoHealthMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = repoHealthMessage,
                color = if (repoHealthMessage.startsWith("OK")) KaliEmerald else KaliAmber,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp
            )
        }
        if (!statusMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = statusMessage, color = KaliCyan, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
        }
        if (installingPackage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = KaliCyan)
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            label = { Text(L10n.searchPlaceholder(language)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("software_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.name }) { pkg ->
                val isInstalled = installedPackages.contains(pkg.name)
                val isBusy = installingPackage == pkg.name
                Surface(
                    color = KaliSurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.5.dp, KaliBorder, RoundedCornerShape(10.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${pkg.name} (${pkg.version})",
                                    color = KaliTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${if (language == AppLanguage.AR) pkg.categoryAr else pkg.categoryEn} • ${pkg.arch} • DL ${pkg.downloadSizeMb}MB / Disk ${pkg.installedSizeMb}MB",
                                    color = KaliCyan,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp
                                )
                            }
                            if (isInstalled) {
                                Button(
                                    onClick = { onRemove(pkg.name) },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = KaliCrimson),
                                    modifier = Modifier.testTag("remove_pkg_${pkg.name}")
                                ) {
                                    Text(L10n.pick(language, "إزالة", "Remove"))
                                }
                            } else {
                                Button(
                                    onClick = { onInstall(pkg.name) },
                                    enabled = !isBusy && pkg.arm64Compatible,
                                    colors = ButtonDefaults.buttonColors(containerColor = KaliBlue),
                                    modifier = Modifier.testTag("install_pkg_${pkg.name}")
                                ) {
                                    Text(L10n.pick(language, "تثبيت", "Install"))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (language == AppLanguage.AR) pkg.descriptionAr else pkg.descriptionEn,
                            color = KaliTextSecondary,
                            fontSize = 12.sp
                        )
                        if (pkg.dependencies.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Deps: ${pkg.dependencies.joinToString(", ")}",
                                color = KaliTextSecondary.copy(alpha = 0.7f),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp
                            )
                        }
                        if (pkg.compatibilityNote.isNotBlank()) {
                            Text(pkg.compatibilityNote, color = KaliAmber, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
