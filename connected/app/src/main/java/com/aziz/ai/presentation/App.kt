package com.aziz.ai.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.stringResource as tr
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.aziz.ai.BuildConfig
import com.aziz.ai.R
import com.aziz.ai.core.*
import com.aziz.ai.domain.*
import com.aziz.ai.navigation.Page
import kotlinx.coroutines.launch

private val colors @Composable get() = MaterialTheme.colorScheme

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun App(state: ScreenState, prefs: Preferences, model: MainViewModel) {
    val page = state.page
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val voice = tr(R.string.voice)
    val keyboard = WindowInsets.isImeVisible
    fun go(target: Page) {
        focus.clearFocus()
        snackbar.currentSnackbarData?.dismiss()
        model.navigate(target)
    }
    BackHandler(page != Page.Home) { go(Page.Home) }
    MaterialTheme(colorScheme = if (prefs.light) Day else Night) {
        Scaffold(
            modifier = Modifier.imePadding(),
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                if (!keyboard) NavigationBar(containerColor = colors.surface) {
                    Page.entries.forEach { item ->
                        NavigationBarItem(
                            selected = page == item, onClick = { go(item) },
                            icon = { Glyph(item.label, Modifier.size(23.dp)) },
                            label = { Text(tr(item.label), fontSize = 11.sp, textAlign = TextAlign.Center) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.primary, selectedTextColor = colors.primary,
                                indicatorColor = colors.primary.copy(.12f),
                                unselectedIconColor = colors.onSurfaceVariant,
                                unselectedTextColor = colors.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                horizontalAlignment = Alignment.CenterHorizontally) {
                if (!keyboard) Text(if (page == Page.Home) "AZIZ AI" else tr(page.label),
                    Modifier.padding(vertical = 16.dp), fontSize = 22.sp,
                    letterSpacing = if (page == Page.Home) 3.sp else 0.sp, fontWeight = FontWeight.Bold)
                if (state.storageError) Text(tr(R.string.error), color = colors.error)
                Box(Modifier.weight(1f).widthIn(max = 600.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    when (page) {
                        Page.Home -> Home()
                        Page.Chat -> Chat(state.conversation)
                        Page.Tasks -> Empty(page, R.string.empty_tasks, R.string.later)
                        Page.Permissions -> Empty(page, R.string.disabled, R.string.none)
                        Page.Settings -> Settings(prefs, model)
                    }
                }
                if (page == Page.Home && !keyboard) Text(tr(R.string.offline),
                    Modifier.padding(horizontal = 14.dp), textAlign = TextAlign.Center,
                    color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 16.sp)
                if (page == Page.Home || page == Page.Chat) {
                    Composer(state.conversation.canSend, state.conversation.draft, model::edit, {
                        focus.clearFocus()
                        model.send()
                    }) {
                        focus.clearFocus()
                        scope.launch {
                            snackbar.currentSnackbarData?.dismiss()
                            snackbar.showSnackbar(voice)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Home() {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val diameter = minOf(maxWidth, (maxHeight - 144.dp).coerceIn(140.dp, 340.dp))
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
            .padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Orb(Modifier.size(diameter))
            Text(tr(R.string.hello), fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(tr(R.string.subtitle), Modifier.padding(top = 6.dp), color = colors.onSurfaceVariant, fontSize = 17.sp)
            Surface(Modifier.padding(vertical = 18.dp), shape = CircleShape,
                color = colors.primary.copy(.08f), contentColor = colors.primary) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(colors.primary, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(R.string.ready), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun Empty(page: Page, title: Int, detail: Int) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Glyph(page.label, Modifier.size(80.dp).background(colors.primary.copy(.08f), CircleShape)
            .padding(20.dp), colors.primary)
        Text(tr(title), Modifier.padding(vertical = 14.dp), fontWeight = FontWeight.Bold,
            fontSize = 20.sp, textAlign = TextAlign.Center)
        Text(tr(detail), color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Chat(chat: Conversation) {
    val messages = chat.messages
    val notice = when (chat.status) {
        Status.Idle -> R.string.offline
        Status.Waiting -> R.string.waiting
        Status.Unavailable -> R.string.unavailable
        Status.Credit -> R.string.credit
        Status.Limit -> R.string.limited
        Status.Failure -> R.string.failure
    }
    if (messages.isEmpty()) Empty(Page.Chat, R.string.empty_chat, R.string.offline)
    else {
        val list = rememberLazyListState()
        LaunchedEffect(messages, chat.status) { list.scrollToItem(messages.size) }
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), state = list,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom)) {
            items(messages) { message ->
                Surface(shape = RoundedCornerShape(18.dp), color = (if (message.fromModel) colors.secondary else colors.primary).copy(.13f),
                    contentColor = colors.onBackground) { Text(if (message.fromModel) "Groq · Qwen 3.6 27B\n" + message.text else message.text, Modifier.padding(14.dp)) }
            }
            item { Text(tr(notice), Modifier.padding(vertical = 8.dp),
                color = colors.onSurfaceVariant, fontSize = 14.sp) }
        }
    }
}

@Composable
private fun Composer(canSend: Boolean, draft: String, edit: (String) -> Unit, send: () -> Unit, mic: () -> Unit) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val micLabel = tr(R.string.mic)
    val sendLabel = tr(R.string.send)
    Row(Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        FilledIconButton(mic, Modifier.size(52.dp).semantics { contentDescription = micLabel },
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = colors.surface, contentColor = colors.primary)) {
            Glyph(R.string.mic, Modifier.size(25.dp))
        }
        TextField(draft, { if (it.length <= 4000) edit(it) }, Modifier.weight(1f), placeholder = { Text(tr(R.string.hint)) },
            singleLine = true, shape = RoundedCornerShape(28.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { send() }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surface, unfocusedContainerColor = colors.surface,
                focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent
            ),
            trailingIcon = {
                FilledIconButton(send, Modifier.semantics { contentDescription = sendLabel }, enabled = canSend,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        disabledContainerColor = colors.primary.copy(.15f), disabledContentColor = colors.primary)) {
                    Glyph(R.string.send, Modifier.size(21.dp).graphicsLayer { scaleX = if (rtl) -1f else 1f })
                }
            })
    }
}

@Composable
private fun Settings(prefs: Preferences, model: MainViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Choice(R.string.language, "العربية", "English", prefs.english, model::language)
        Choice(R.string.appearance, tr(R.string.dark), tr(R.string.light), prefs.light, model::appearance)
        Text(tr(R.string.about), color = colors.primary)
        Text("AZIZ AI   ·   " + tr(R.string.version, BuildConfig.VERSION_NAME))
        HorizontalDivider(color = colors.onSurfaceVariant.copy(.25f))
        Text(tr(R.string.privacy), color = colors.primary)
        Text(tr(R.string.details), color = colors.onSurfaceVariant)
    }
}

@Composable
private fun Choice(title: Int, first: String, second: String, selected: Boolean, change: (Boolean) -> Unit) {
    Text(tr(title), color = colors.primary)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(first, second).forEachIndexed { index, label ->
            FilterChip(selected == (index == 1), { change(index == 1) },
                label = { Text(label, Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colors.primary,
                    selectedLabelColor = colors.onPrimary))
        }
    }
}
