package com.rhythm.rhythm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay


interface ListAction {
    fun copyRhythm(id: Long)
    fun deleteRhythm(id: Long)
}


@Composable
fun ListScreen(
    repo: RhythmRepository,
    onSelect: (Long) -> Unit,
    onEdit: (Long) -> Unit,
    onAdd: () -> Unit,
    selectedRhythmId: Long? = null,
) {
    val vm = viewModel { ListViewModel(repo) }
    val state by vm.state.collectAsState()


    LaunchedEffect(Unit) {
        vm.loadRhythms()
    }


    selectedRhythmId?.let { id ->
        LaunchedEffect(id) {
            vm.selectRhythm(id)
        }
    }


    RhythmList(
        rhythms = state.rhythms,
        selectedRhythmId = state.selectedRhythmId,
        listAction = vm,
        onSelect = onSelect,
        onEdit = onEdit,
        onAdd = onAdd
    )
}


@Composable
fun RhythmList(
    rhythms: List<RhythmWithTotalDuration>,
    selectedRhythmId: Long?,
    listAction: ListAction,
    onSelect: (Long) -> Unit,
    onEdit: (Long) -> Unit,
    onAdd: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "节奏列表",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            

            IconButton(onClick = onAdd) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "增加节奏",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }


        val listState = rememberLazyListState()
        

        LaunchedEffect(selectedRhythmId) {
            delay(100)
            listState.scrollToItem(0)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            state = listState
        ) {
            selectedRhythmId?.let { selectedId ->
                rhythms.find { it.id == selectedId }?.let { selectedRhythm ->
                    item {
                        RhythmItem(
                            rhythm = selectedRhythm,
                            isSelected = true,
                            onSelect = onSelect,
                            onEdit = onEdit,
                            onCopy = listAction::copyRhythm,
                            onDelete = listAction::deleteRhythm
                        )
                    }
                }
            }


            val otherRhythms = rhythms.filter { it.id != selectedRhythmId }
            items(otherRhythms) { rhythm ->
                RhythmItem(
                    rhythm = rhythm,
                    isSelected = false,
                    onSelect = onSelect,
                    onEdit = onEdit,
                    onCopy = listAction::copyRhythm,
                    onDelete = listAction::deleteRhythm
                )
            }
        }
    }
}


@Composable
fun RhythmItem(
    rhythm: RhythmWithTotalDuration,
    isSelected: Boolean,
    onSelect: (Long) -> Unit,
    onEdit: (Long) -> Unit,
    onCopy: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        onClick = { onSelect(rhythm.id) },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
            ) {
                Text(
                    text = rhythm.name,
                    fontSize = 18.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    text = "总时长: ${rhythm.totalDuration.toMinutesAndSeconds()}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            

            Row(
                modifier = Modifier.padding(start = 4.dp)
            ) {
                val iconSize = 20.dp
                IconButton(
                    onClick = { onEdit(rhythm.id) }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "编辑",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(iconSize)
                    )
                }
                
                IconButton(
                    onClick = { onCopy(rhythm.id) }
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_copy_all),
                        contentDescription = "复制",
                        tint = Color(0xFF2196F3),
                        modifier = Modifier.size(iconSize)
                    )
                }
                
                IconButton(
                    onClick = { onDelete(rhythm.id) }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "删除",
                        tint = Color(0xFFF44336),
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RhythmListPreview() {
    RhythmList(
        (1..100).map {
            RhythmWithTotalDuration(
                id = it.toLong(),
                name = "节奏$it",
                totalDuration = it * 6
            )
        },
        selectedRhythmId = 2,
        listAction = object : ListAction {
            override fun copyRhythm(id: Long) {}
            override fun deleteRhythm(id: Long) {}
        },
        onSelect = {},
        onEdit = {},
        onAdd = {}
    )
}