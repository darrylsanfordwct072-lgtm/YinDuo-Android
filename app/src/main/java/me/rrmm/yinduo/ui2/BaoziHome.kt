package me.rrmm.yinduo.ui2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import me.rrmm.yinduo.R
import me.rrmm.yinduo.player.PlayerUi

private val Pink = Color(0xFFFF8F6B)
private fun clock(ms: Long): String { val s = (ms / 1000).coerceAtLeast(0); return "%d:%02d".format(s / 60, s % 60) }

/** 包子汽水播放页：大封面、歌词、全屏歌词、收藏/评论/下载、进度播放、底部导航。 */
@Composable
fun BaoziHome(
    ui: PlayerUi,
    onToggle: () -> Unit, onNext: () -> Unit, onPrev: () -> Unit,
    onLike: () -> Unit, onComments: () -> Unit, onDownload: () -> Unit,
    onSeek: (Long) -> Unit, onCycleMode: () -> Unit,
    onOpenTab: (PanelTab) -> Unit, onQueue: () -> Unit = {},
) {
    var fullLyric by remember { mutableStateOf(false) }
    val song = ui.current
    val curIdx = ui.lyrics.indexOfLast { it.startMs <= ui.positionMs && it.text.isNotBlank() }
    Box(Modifier.fillMaxSize().background(Color(0xFF14100E))) {
        if (song?.cover != null) AsyncImage(song.cover, null, Modifier.fillMaxSize().blur(48.dp), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(0.25f), Color.Black.copy(0.55f), Color(0xFF14100E)))))
        if (fullLyric) {
            val state = rememberLazyListState()
            LaunchedEffect(curIdx) { if (curIdx >= 0) state.animateScrollToItem(maxOf(0, curIdx - 3)) }
            Column(Modifier.fillMaxSize().padding(horizontal = 28.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.KeyboardArrowDown, "返回", tint = Color.White,
                        modifier = Modifier.size(32.dp).clickable { fullLyric = false })
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(song?.name ?: "包子音乐", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(song?.artistText ?: "", color = Color.White.copy(0.6f), fontSize = 13.sp, maxLines = 1)
                    }
                }
                if (ui.lyrics.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("暂无歌词", color = Color.White.copy(0.6f), fontSize = 16.sp)
                } else LazyColumn(state = state, modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 160.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                    itemsIndexed(ui.lyrics) { i, line ->
                        Column(Modifier.fillMaxWidth().clickable { onSeek(line.startMs) }) {
                            Text(line.text, color = if (i == curIdx) Color.White else Color.White.copy(0.45f),
                                fontSize = if (i == curIdx) 26.sp else 19.sp,
                                fontWeight = if (i == curIdx) FontWeight.Bold else FontWeight.Normal)
                            line.translation?.takeIf { it.isNotBlank() }?.let {
                                Text(it, color = Color.White.copy(0.4f), fontSize = 14.sp)
                            }
                        }
                    }
                }
                PlayControls(ui, onToggle, onNext, onPrev, onCycleMode, onQueue)
                Spacer(Modifier.height(28.dp))
            }
            return@Box
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.Image(painterResource(R.mipmap.ic_launcher), null,
                    Modifier.size(36.dp).clip(CircleShape))
                Spacer(Modifier.width(10.dp))
                Row(Modifier.weight(1f).height(40.dp).background(Color.White.copy(0.16f), RoundedCornerShape(20.dp))
                    .clickable { onOpenTab(PanelTab.SEARCH) }.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Search, null, tint = Color.White.copy(0.7f), modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("搜歌曲、歌手、歌单", color = Color.White.copy(0.65f), fontSize = 14.sp)
                }
                Spacer(Modifier.width(10.dp))
                Icon(Icons.Filled.Settings, "设置", tint = Color.White,
                    modifier = Modifier.size(26.dp).clickable { onOpenTab(PanelTab.SETTINGS) })
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().weight(1f, fill = false).aspectRatio(1f).clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(0.08f)), contentAlignment = Alignment.Center) {
                if (song?.cover != null) AsyncImage(song.cover, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else androidx.compose.foundation.Image(painterResource(R.mipmap.ic_launcher), null, Modifier.size(180.dp).clip(CircleShape))
            }
            Spacer(Modifier.height(20.dp))
            Text(song?.name ?: "包子音乐", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song?.artistText ?: "点底部发现，选一首歌", color = Color.White.copy(0.6f), fontSize = 15.sp, maxLines = 1)
            val status = when {
                ui.fail != null -> ui.fail.first + "：" + ui.fail.second
                ui.feedLoading -> "正在拉取推荐…"
                song != null && ui.quality == null && !ui.playing -> "正在取「${song.name}」…"
                song == null -> "队列是空的：点播放放推荐，或点发现选歌（需先登录音乐平台）"
                else -> null
            }
            if (status != null) Text(status, color = if (ui.fail != null) Color(0xFFFF9F0A) else Color.White.copy(0.55f),
                fontSize = 13.sp, maxLines = 2, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(14.dp))
            Column(Modifier.fillMaxWidth().height(84.dp).clickable { fullLyric = true }) {
                for (d in -1..1) {
                    val line = ui.lyrics.getOrNull(curIdx + d)
                    Text(line?.text ?: if (d == 0) "暂无歌词" else "", maxLines = 1, overflow = TextOverflow.Ellipsis,
                        color = if (d == 0) Color.White else Color.White.copy(0.45f),
                        fontSize = if (d == 0) 19.sp else 15.sp,
                        fontWeight = if (d == 0) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(vertical = 3.dp))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ActionBtn(if (ui.liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    if (ui.liked) Pink else Color.White, "收藏", onLike)
                ActionBtn(Icons.Filled.ChatBubbleOutline, Color.White,
                    if (ui.commentCount > 0) ui.commentCount.toString() else "评论", onComments)
                ActionBtn(Icons.Filled.Share, Color.White, "分享") { onOpenTab(PanelTab.TODAY) }
                ActionBtn(Icons.Filled.ArrowCircleDown, Color.White, "下载", onDownload)
            }
            Spacer(Modifier.height(8.dp))
            var scrub by remember(song?.key) { mutableStateOf<Float?>(null) }
            val dur = ui.durationMs.coerceAtLeast(1)
            Slider(value = scrub ?: (ui.positionMs.toFloat() / dur).coerceIn(0f, 1f),
                onValueChange = { scrub = it },
                onValueChangeFinished = { scrub?.let { onSeek((it * dur).toLong()) }; scrub = null },
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Pink,
                    inactiveTrackColor = Color.White.copy(0.25f)))
            Row(Modifier.fillMaxWidth()) {
                Text(clock(ui.positionMs), color = Color.White.copy(0.6f), fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text(clock(ui.durationMs), color = Color.White.copy(0.6f), fontSize = 12.sp)
            }
            PlayControls(ui, onToggle, onNext, onPrev, onCycleMode, onQueue)
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth().padding(bottom = 22.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                NavBtn(Icons.Filled.Home, "首页") { onOpenTab(PanelTab.TODAY) }
                NavBtn(Icons.Filled.Explore, "发现") { onOpenTab(PanelTab.TODAY) }
                NavBtn(Icons.Filled.Search, "搜索") { onOpenTab(PanelTab.SEARCH) }
                NavBtn(Icons.Filled.Person, "我的") { onOpenTab(PanelTab.MINE) }
            }
        }
    }
}

@Composable
private fun ActionBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(64.dp).clickable { onClick() }.padding(vertical = 6.dp)) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(27.dp))
        Text(label, color = Color.White.copy(0.75f), fontSize = 12.sp)
    }
}

@Composable
private fun NavBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(64.dp).clickable { onClick() }.padding(vertical = 4.dp)) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(25.dp))
        Text(label, color = Color.White.copy(0.8f), fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun PlayControls(ui: PlayerUi, onToggle: () -> Unit, onNext: () -> Unit, onPrev: () -> Unit, onCycleMode: () -> Unit, onQueue: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly) {
        Icon(Icons.Filled.Repeat, ui.playMode.title, tint = Color.White.copy(0.85f),
            modifier = Modifier.size(26.dp).clickable { onCycleMode() })
        Icon(Icons.Filled.SkipPrevious, "上一首", tint = Color.White,
            modifier = Modifier.size(40.dp).clickable { onPrev() })
        Box(Modifier.size(68.dp).background(Color.White, CircleShape).clickable { onToggle() },
            contentAlignment = Alignment.Center) {
            Icon(if (ui.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, "播放暂停",
                tint = Color.Black, modifier = Modifier.size(38.dp))
        }
        Icon(Icons.Filled.SkipNext, "下一首", tint = Color.White,
            modifier = Modifier.size(40.dp).clickable { onNext() })
        Icon(Icons.Filled.QueueMusic, "待播清单", tint = Color.White.copy(0.85f),
            modifier = Modifier.size(26.dp).clickable { onQueue() })
    }
}
