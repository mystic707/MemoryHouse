package com.mysticagit.memoryhouse.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mysticagit.memoryhouse.Config

/**
 * 잠금 화면 위에 뜨는 시작 안내 팝업.
 *
 * 바깥을 누르거나 백키로 닫는 것은 "확인" 과 같게 취급한다.
 * "오늘은 그만보기" 만 [onSnoozeToday] 로 따로 알린다.
 */
@Composable
fun NoticeDialog(
    onConfirm: () -> Unit,
    onSnoozeToday: () -> Unit,
) {
    var showInstallGuide by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onConfirm) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)) {
                // 글자 크기를 키운 기기에서도 아래 버튼이 화면 밖으로 밀리지 않게 본문만 스크롤한다.
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                ) {
                    Text(
                        text = "안내",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "가족 사진첩은 Google Drive와 연동되어 있습니다.\n\n" +
                            "아래 Google Drive 링크로 접속하면 뷰어 권한으로 사진을 볼 수 있습니다.\n\n" +
                            "사진첩 폴더에 접근 권한이 있는 Google 계정이 이미 있다면, " +
                            "그 계정으로 파일을 업로드할 수도 있습니다.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                    CopyableLink(url = Config.NOTICE_DRIVE_URL)
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { showInstallGuide = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("가족 사진첩 설치를 위한 가이드")
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onSnoozeToday) {
                        Text(
                            text = "오늘은 그만보기",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = onConfirm) { Text("확인") }
                }
            }
        }
    }

    if (showInstallGuide) {
        InstallGuideDialog(onDismiss = { showInstallGuide = false })
    }
}

/** 길게 눌러 선택할 수 있는 주소와, 한 번에 복사하는 아이콘. */
@Composable
private fun CopyableLink(url: String) {
    val context = LocalContext.current

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // weight 는 Row 의 직계 자식에만 먹는다. SelectionContainer 는 안쪽에 레이아웃을 한 겹 더
            // 두므로 여기에 직접 weight 를 주면 무시되고, 주소가 폭을 다 차지해 복사 아이콘이 밀려난다.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp),
            ) {
                SelectionContainer {
                    Text(
                        text = url,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            IconButton(
                onClick = {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Google Drive 링크", url))
                    // Android 13 부터는 시스템이 복사 알림을 직접 띄우므로 겹치지 않게 한다.
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                        Toast.makeText(context, "링크를 복사했습니다", Toast.LENGTH_SHORT).show()
                    }
                },
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "링크 복사",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun InstallGuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("가족 사진첩 설치를 위한 가이드") },
        text = {
            SelectionContainer {
                Text(
                    text = "가족 사진첩은 초대받은 Google 계정으로만 Play 스토어에서 내려받을 수 있습니다.\n\n" +
                        "설치를 원하시면 추가할 Google 계정을 " +
                        "${Config.NOTICE_CONTACT_EMAIL} 으로 메일로 보내주세요.\n\n" +
                        "설치할 때는 Play 스토어에 해당 Google 계정으로 로그인되어 있어야 합니다.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("확인") }
        },
    )
}
