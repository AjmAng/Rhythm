package com.rhythm.rhythm

import android.app.Activity
import android.media.SoundPool
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import java.util.Locale


interface HomeAction {
    fun start()
    fun pause()
    fun reset()
    fun skip()
}

@Composable
fun HomeScreen(
    repo: RhythmRepository,
    mainViewModel: MainViewModel,
    onSettingJump: (Long) -> Unit ? = {}
){
    val vm = viewModel { HomeViewModel(repo) }
    val state by vm.state.collectAsState()
    val context = LocalContext.current

    val showingId by mainViewModel.currentId.collectAsState()
    LaunchedEffect(showingId) {
        vm.load(showingId)
    }

    DisposableEffect(Unit) {
        val window = (context as Activity).window
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    Home(state, vm, onSettingJump)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(
    state: HomeState,
    action: HomeAction,
    onSettingJump: (Long) -> Unit?
) {
    val rhythm = state.rhythm
    val beat = rhythm.beats[state.currentBeatIndex]

    val context = LocalContext.current
    val soundPool = rememberSoundPool()
    var dingId by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        soundPool.load(context, R.raw.ding, 1)
        soundPool.setOnLoadCompleteListener { _, sampleId, _ ->
            dingId = sampleId
        }
    }

    val seconds = remember { Animatable(state.tick.toFloat()) }

    LaunchedEffect(state.isRunning,state.tick) {
        val tick = state.tick.toFloat()
        if (seconds.value >= tick + 0.5f) {
            seconds.snapTo(0.0f)
        }
        if(state.isRunning){
            seconds.animateTo(
                tick + 1,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )
        }
    }
    LaunchedEffect(state.tick) {
        val notificationUpperBound = 3
        if(beat.duration - state.tick  < notificationUpperBound || state.tick == 0 && state.currentBeatIndex > 0){
            soundPool.play(dingId, 1f, 1f, 0, 0, 1f)
        }
    }
    val progress = seconds.value  / beat.duration

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Box(
            modifier = Modifier
                .height(80.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = rhythm.name,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }


        HorizontalDivider(
            thickness = 2.dp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))


        Box(
            modifier = Modifier
                .size(340.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {

            CircularProgress(
                progress = 1f,
                strokeWidth = 30f,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(320.dp)
            )


            CircularProgress(
                progress = progress,
                strokeWidth = 30f,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(320.dp)
            )



            val restTime = beat.duration - state.tick
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = restTime.toMinutesAndSeconds(),
                    fontSize = 76.sp,
                )
                Text(
                    text = beat.name,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 12.dp),
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            ControlButton(
                icon = Icons.Default.Refresh,
                contentDescription = "重置",
                onClick = {
                    action.reset()
                },
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                size = 72.dp
            )

            Spacer(modifier = Modifier.width(40.dp))


            ControlButton(
                icon = if (state.isRunning) ImageVector.vectorResource(R.drawable.ic_pause) else Icons.Default.PlayArrow,
                contentDescription = if (state.isRunning) "暂停" else "开始",
                onClick = { if (state.isRunning){
                    action.pause()

                }else{ action.start()} },
                iconColor = Color.White,
                backgroundColor = Color.Green,
                size = 90.dp,
            )

            Spacer(modifier = Modifier.width(40.dp))

            ControlButton(
                icon = ImageVector.vectorResource(R.drawable.ic_skip_next),
                contentDescription = "跳过",
                onClick = {
                    action.skip()
                },
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                size = 72.dp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        val nextBeat = rhythm.beats.getOrNull(state.currentBeatIndex + 1)
        val restTime = beat.duration - state.tick  +  if (nextBeat != null) {
            rhythm.beats.subList(state.currentBeatIndex + 1, rhythm.beats.size).sumOf { it.duration }
        } else {
            0
        }
        Notion(nextBeat, restTime)

        Spacer(modifier = Modifier.height(24.dp))


        HorizontalDivider(
            thickness = 2.dp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        ControlButton(
            icon = Icons.Default.Settings,
            contentDescription = "设置",
            onClick = { onSettingJump(rhythm.id) },
            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            size = 64.dp
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun Notion(nextBeat: Beat?, restTime: Int) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            Color(0xFFFFB74D).copy(alpha = 0.1f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_schedule),
                        contentDescription = null,
                        tint = Color(0xFFFFB74D),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column {
                    if (nextBeat != null) {
                        Text(
                            text = "即将开始",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${nextBeat.name}  ${nextBeat.duration.toMinutesAndSeconds()}",
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "最后一个节拍",
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }


                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "总剩余时间",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = restTime.toMinutesAndSeconds(),
                    fontSize = 18.sp,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.SemiBold
                )
            }

        }
    }
}


@Composable
fun CircularProgress(
    progress: Float,
    color: Color,
    strokeWidth: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        val diameter = size.minDimension
        val radius = diameter / 2f - stroke.width / 2f
        val centerX = size.width / 2f
        val centerY = size.height / 2f

        drawCircle(
            color = color,
            radius = radius,
            center = Offset(centerX, centerY),
            style = stroke
        )

        val startAngle = -90f
        val sweepAngle = 360f * progress

        drawArc(
            color = color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            style = stroke
        )
    }
}


@Composable
fun ControlButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    backgroundColor: Color,
    iconColor: Color,
    size: Dp
) {
    Card(
        modifier = Modifier.size(size),
        shape = CircleShape,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

@Composable
fun rememberSoundPool(): SoundPool {
    return remember {
        SoundPool.Builder().setMaxStreams(4).build().apply {
            setOnLoadCompleteListener { _, _, _ -> }
        }
    }.also { pool ->
        DisposableEffect(Unit) {
            onDispose { pool.release() }
        }
    }
}

@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun HomePreview() {
    val state = remember {  mutableStateOf( HomeState(
        currentBeatIndex = 0,
        tick = 0,
        isRunning = false,

        rhythm = Rhythm(
            id = 0,
            name = "测试节奏",
            beats = listOf(
                Beat(
                    id = 1,
                    rhythmId = 1,
                    name = "拍1",
                    duration = 4
                ),
                Beat(
                    id = 2,
                    rhythmId = 1,
                    name = "拍2",
                    duration = 4
                ),
                Beat(
                    id = 3,
                    rhythmId = 1,
                    name = "拍3",
                    duration = 4
                ),
                Beat(
                    id = 4,
                    rhythmId = 1,
                    name = "拍4",
                    duration = 4
                )
            )
        )
    )
    )}

    LaunchedEffect(state.value.isRunning) {
        while (state.value.isRunning) {
            delay(1_000)
            state.value = state.value.let { old ->
                val beat = old.rhythm.beats[old.currentBeatIndex]
                if (old.tick < beat.duration - 1) {
                    old.copy(tick = old.tick + 1)
                } else {
                    old.copy(
                        currentBeatIndex = (old.currentBeatIndex + 1) % old.rhythm.beats.size,
                        tick = 0
                    )
                }
            }
        }
    }

        Home(
            state = state.value,
            action = object : HomeAction {
                override fun start() {
                    state.value = state.value.copy(isRunning = true)
                }
                override fun pause() {
                    state.value = state.value.copy(isRunning = false)
                }
                override fun reset() {
                    state.value = state.value.copy(
                        currentBeatIndex = 0,
                        tick = 0,
                        isRunning = false
                    )
                }
                override fun skip() {
                    state.value = state.value.copy(
                        currentBeatIndex = (state.value.currentBeatIndex + 1) % state.value.rhythm.beats.size,
                        tick = 0
                    )
                }
            },
            onSettingJump = {}
        )

}

fun Int.toMinutesAndSeconds(): String {
    val minutes = this / 60
    val seconds = this % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}
