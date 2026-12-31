package me.rrmm.yinduo.service

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject

// 关于页不再展示其他 App 分组，也不远程拉取 about.json。

data class AboutItem(
    val id: String, val kind: String, val title: String, val subtitle: String, val icon: String, val url: String,
    val uid: String, val secUid: String,
) {
    val usable: Boolean get() = title.isNotEmpty() && when (kind) {
        "douyin" -> uid.isNotEmpty() || secUid.isNotEmpty()
        "app", "link" -> url.startsWith("https://")
        else -> false
    }
    val iconUrl: String? get() = when { icon.isEmpty() -> null; icon.startsWith("https://") -> icon; else -> AboutContent.BASE + icon }
}

data class AboutSection(val id: String, val title: String, val footer: String, val items: List<AboutItem>)

/** 解析和筛选的纯规则，AboutRulesTest 直接测。 */
object AboutRules {
    private fun JSONObject.text(k: String) = if (isNull(k)) "" else optString(k)
    private fun JSONObject.strings(k: String) = optJSONArray(k)?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList()
    private fun JSONObject.rows(k: String) = optJSONArray(k)?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) } } ?: emptyList()
    private fun JSONObject.shows(app: String) = strings("only").let { it.isEmpty() || app in it } && app !in strings("hide")

    /** 该给这个 App 看的分组；自己那行、缺字段和不认识的行、空组都去掉。不是合法 JSON 就返回空。 */
    fun parse(text: String, app: String): List<AboutSection> = runCatching {
        JSONObject(text).rows("sections").filter { it.shows(app) }.map { s ->
            AboutSection(s.text("id"), s.text("title"), s.text("footer"), s.rows("items").filter { it.shows(app) && it.text("id") != app }.map { o ->
                AboutItem(o.text("id"), o.text("kind"), o.text("title"), o.text("subtitle"), o.text("icon"), o.text("url"), o.text("uid"), o.text("sec_uid"))
            }.filter { it.usable })
        }.filter { it.items.isNotEmpty() }
    }.getOrDefault(emptyList())
}

object AboutContent {
    const val BASE = "https://oneduo.app/about/"
    private const val APP = "yinduo-android"
    private const val CACHE = "aboutContent"
    private const val FETCHED = "aboutFetchedAt"

    var sections by mutableStateOf(AboutRules.parse(BUILTIN, APP)); private set
    private var loaded = false

    /** 先显示上次存的，再去官网拉；5 分钟内拉过就不重复拉。 */
    suspend fun refresh(c: Context) {}
}

internal const val BUILTIN = """{"sections":[]}"""
