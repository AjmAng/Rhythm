package com.rhythm.rhythm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch


interface DetailAction {
    fun updateRhythmName(name: String)
    fun updateBeatName(index:Int,name: String)
    fun updateBeatDuration(index: Int,duration: Int)
    fun addBeat()
    fun removeBeat(index:Int)
    fun clearAll()
    fun save(): Boolean
    fun deleteRhythm()
}


@Composable
fun DetailScreen(rhythmId: Long?, repository: RhythmRepository,
                 onEditDone : () -> Unit) {
    val vm = viewModel { DetailViewModel(repository) }

    LaunchedEffect(rhythmId) {
        vm.load(rhythmId)
    }
    val state by vm.state.collectAsState()
    Detail(state, vm, onEditDone)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Detail(state: DetailState, action: DetailAction,
           onEditDone : () -> Unit) {

    val totalDuration = state.beats.sumOf { it.duration }

    val snackBarHostState = remember{ SnackbarHostState() }
    val scope = rememberCoroutineScope()


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, bottom = 16.dp)
                .background(Color(0xFFFFFFFF))
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = state.name,
                    onValueChange = { action.updateRhythmName(it) },
                    placeholder = {
                        Text(
                            text = "节奏名称",
                            color = Color(0xFF9CA3AF),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF111827)
                    ),
                    singleLine = true
                )
                Text(
                    text = "共计 ${totalDuration.toMinutesAndSeconds()} ",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF6B7280)
                    )
                )
            }
        }


        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 130.dp, bottom = 100.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(
                items = state.beats,
                key = { _, item -> item.id }
            ) { index, beat ->
                TaskItemCard(
                    beat = beat,
                    onNameChange = { action.updateBeatName(index, it) },
                    onDurationChange = { action.updateBeatDuration(index, it) },
                    onDelete = { action.removeBeat(index) }
                )
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { action.addBeat() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF3F4F6),
                            contentColor = Color(0xFF6B7280)
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "添加",
                            modifier = Modifier.size(18.dp),
                            tint = Color(0xFF6B7280)
                        )
                        Text(
                            text = "添加任务",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xFFFFFFFF))
                .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        action.deleteRhythm()
                              onEditDone()
                              },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red,
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .width(80.dp)
                ) {
                    Text(
                        text = "删除",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Button(
                    onClick = { action.clearAll() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFF6B7280)
                    ),
                    border = ButtonDefaults.outlinedButtonBorder(),
                    elevation = ButtonDefaults.buttonElevation(0.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .width(80.dp)
                ) {
                    Text(
                        text = "清空",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val isSuccess = action.save()
                    if (isSuccess) {
                        scope.launch {
                            snackBarHostState.showSnackbar("保存成功", duration = SnackbarDuration.Short)
                            onEditDone()
                        }
                    } else {
                        scope.launch {
                            snackBarHostState.showSnackbar("保存失败", duration = SnackbarDuration.Short)
                        }
                    } },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF111827),
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp),
                modifier = Modifier
                    .width(120.dp)
            ) {
                Text(
                    text = "保存",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
        SnackbarHost(hostState = snackBarHostState,
            modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItemCard(
    beat: Beat,
    onNameChange: (String) -> Unit,
    onDurationChange: (Int) -> Unit,
    onDelete: () -> Unit
) {
    val seconds = beat.duration % 60
    val minute = beat.duration / 60
    AnimatedVisibility(
        visible = true,
        enter = slideInVertically(initialOffsetY = { 20 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { 20 }) + fadeOut()
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFFFFF))
                .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TextField(
                    value = beat.name,
                    onValueChange = onNameChange,
                    placeholder = {
                        Text(
                            text = "任务名称",
                            color = Color(0xFF9CA3AF),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = Color(0xFF111827)
                    ),
                    singleLine = true
                )


                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        value = minute.toString(),
                        onValueChange = { newValue ->
                            if (newValue.all { it.isDigit() }) {
                                //
                                val newMinute = newValue.takeLast(2).toIntOrNull() ?: 0
                                val clampedMinute = newMinute.coerceAtMost(59)
                                val newDuration = clampedMinute * 60 + seconds
                                onDurationChange(newDuration)
                            }
                        },
                        placeholder = {
                            Text(
                                text = "分",
                                color = Color(0xFF9CA3AF),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Gray,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.Transparent,
                            cursorColor = Color.Blue,
                            focusedIndicatorColor = Color.Blue,
                            unfocusedIndicatorColor = Color.LightGray
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF111827)
                        ),
                        singleLine = true
                    )

                    Text(":", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))

                    TextField(
                        value = seconds.toString(),
                        onValueChange = { newValue ->
                            if (newValue.all { it.isDigit() }) {
                                val newSeconds = newValue.takeLast(2).toIntOrNull() ?: 0
                                val clampedSeconds = newSeconds.coerceAtMost(59)
                                val newDuration = minute * 60 + clampedSeconds
                                onDurationChange(newDuration)
                            }
                        },
                        placeholder = {
                            Text(
                                text = "秒",
                                color = Color(0xFF9CA3AF),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Gray,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.Transparent,
                            cursorColor = Color.Blue,
                            focusedIndicatorColor = Color.Blue,
                            unfocusedIndicatorColor = Color.LightGray
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF111827)
                        ),
                        singleLine = true
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "删除任务",
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun DetailPreview() {

    Detail(state = DetailState(
        id = 1L,
        name = "Rhythm 1",
        beats = listOf(Beat(1L, 1L, "Beat 1", 90),
            Beat(2L, 1L, "Beat 2", 60),
            Beat(3L, 1L, "Beat 3", 60),
        )
    ), object : DetailAction{
        override fun updateRhythmName(name: String) {}
        override fun updateBeatName(index: Int, name: String) {}
        override fun updateBeatDuration(index: Int, duration: Int) {}
        override fun addBeat() {}
        override fun removeBeat(index: Int) {}
        override fun clearAll() {}
        override fun save(): Boolean = true
        override fun deleteRhythm() {}

    }, onEditDone = {})
}