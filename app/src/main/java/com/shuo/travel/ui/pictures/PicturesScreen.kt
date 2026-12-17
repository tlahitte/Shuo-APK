package com.shuo.travel.ui.pictures

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shuo.travel.R
import com.shuo.travel.domain.SearchEngine
import com.shuo.travel.ui.components.*
import com.shuo.travel.ui.theme.LocalDark

@Composable
internal fun PicturesScreen(excluded: MutableList<Int>) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var labels by rememberSaveable { mutableStateOf(true) }
    var query by rememberSaveable { mutableStateOf<String?>(null) }
    val section = pictureSections[selected]
    val scrollPositions = rememberSaveableStateHolder()
    val searching = query != null
    val focus = LocalFocusManager.current
    val context = LocalContext.current
    val pictures = if (!searching) section.pictures else {
        // Normalize the catalog once per search session instead of on every keystroke.
        val index = remember(context) {
            pictureSections.flatMap { group ->
                val title = SearchEngine.normalize(context.getString(group.title))
                group.pictures.map { picture ->
                    val label = SearchEngine.normalize(context.getString(picture.label))
                    picture to "$label $title"
                }
            }
        }
        remember(query, index) {
            val terms = SearchEngine.normalize(query.orEmpty()).split(' ')
            index.mapNotNull { (picture, text) -> picture.takeIf { terms.all(text::contains) } }
        }
    }
    BackHandler(searching) { query = null }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            if (searching) {
                PictureSearch(query.orEmpty(), { query = it }, { query = null })
            } else {
                Header(stringResource(section.title), stringResource(R.string.picture_hint), action = {
                    Row {
                        Action(if (labels) "eye" else "eye-off",
                            stringResource(if (labels) R.string.picture_hide_labels else R.string.picture_show_labels)) {
                            labels = !labels
                        }
                        Action("search", stringResource(R.string.picture_search), filled = true) { query = "" }
                    }
                })
            }
        }
        Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTabs(if (searching) -1 else selected) {
                query = null
                selected = it
            }
            if (pictures.isEmpty()) EmptyState(stringResource(R.string.picture_empty))
            else scrollPositions.SaveableStateProvider(if (searching) "search" else section.id) {
                key(query) {
                    PictureGrid(pictures, labels, excluded) { picture ->
                        focus.clearFocus()
                        if (!excluded.remove(picture.image)) excluded.add(picture.image)
                    }
                }
            }
        }
    }
}

@Composable
private fun PictureSearch(query: String, change: (String) -> Unit, close: () -> Unit) {
    val requester = remember { FocusRequester() }
    val focus = LocalFocusManager.current
    var initialFocus by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        if (initialFocus) requester.requestFocus()
        initialFocus = false
    }
    OutlinedTextField(query, change, Modifier.fillMaxWidth().focusRequester(requester).testTag("picture-search"),
        singleLine = true, shape = RoundedCornerShape(16.dp),
        placeholder = { Text(stringResource(R.string.picture_search)) },
        leadingIcon = { Action("arrow-left", stringResource(R.string.back), onClick = close) },
        trailingIcon = { if (query.isNotEmpty()) Action("x", stringResource(R.string.clear_search)) { change("") } },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }))
}

@Composable
private fun SectionTabs(selected: Int, select: (Int) -> Unit) {
    BoxWithConstraints(Modifier.width(52.dp).fillMaxHeight()) {
        val height = ((maxHeight - 4.dp) / pictureSections.size - 8.dp).coerceIn(48.dp, 58.dp)
        Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup().padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pictureSections.forEachIndexed { index, section ->
                val active = index == selected
                val accent = if (LocalDark.current) lerp(section.color, Color.White, .43f) else section.color
                Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(16.dp))
                    .background(if (active) section.color else accent.copy(alpha = if (LocalDark.current) .16f else .12f))
                    .testTag("section-${section.id}")
                    .selectable(active, role = Role.Tab) { select(index) },
                    contentAlignment = Alignment.Center) {
                    Icon(painterResource(section.icon), stringResource(section.title),
                        Modifier.size(if (active) 28.dp else 24.dp), tint = if (active) Color.White else accent)
                }
            }
        }
    }
}

@Composable
private fun PictureGrid(pictures: List<Picture>, labels: Boolean, excluded: List<Int>, toggle: (Picture) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth < 240.dp -> 2
            maxWidth < 420.dp -> 3
            else -> (maxWidth / 104.dp).toInt()
        }
        LazyVerticalGrid(GridCells.Fixed(columns), Modifier.fillMaxSize().testTag("picture-grid"),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 14.dp)) {
            items(pictures, key = { it.image }) { picture ->
                val name = stringResource(picture.label)
                val marked = picture.image in excluded
                val state = stringResource(if (marked) R.string.picture_excluded else R.string.picture_unmarked)
                val shape = RoundedCornerShape(16.dp)
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, shape)
                    .clip(shape)
                    .semantics { stateDescription = state }
                    .toggleable(marked, role = Role.Checkbox) { toggle(picture) }
                    .padding(vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(picture.image), if (labels) null else name,
                        Modifier.fillMaxWidth(if (labels) .72f else .83f).aspectRatio(1f)
                            .then(if (marked) Modifier.prohibitionMark() else Modifier))
                    if (labels) Label(name, 12, weight = FontWeight.Medium, align = TextAlign.Center,
                        modifier = Modifier.padding(start = 3.dp, end = 3.dp, top = 4.dp))
                }
            }
        }
    }
}

// Draw above the artwork without changing the tile bounds or moving adjacent pictures.
private fun Modifier.prohibitionMark() = drawWithContent {
    scale(.80f) { this@drawWithContent.drawContent() }
    val diameter = size.minDimension
    val radius = diameter * .45f
    val diagonal = Offset(radius * .7071f, radius * .7071f)
    fun sign(color: Color, width: Float) {
        drawCircle(color, radius, style = Stroke(width))
        drawLine(color, center - diagonal, center + diagonal, strokeWidth = width)
    }
    // The pale outline separates the slash from red foods and dark backgrounds.
    sign(Color.White, diameter * .098f)
    sign(Color(0xFFE51B2B), diameter * .068f)
}
