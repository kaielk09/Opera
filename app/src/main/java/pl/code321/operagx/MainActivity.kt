package pl.code321.operagx

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var address: EditText
    private lateinit var home: LinearLayout
    private lateinit var browser: LinearLayout
    private lateinit var progress: ProgressBar
    private lateinit var engineButton: TextView
    private val engines = linkedMapOf(
        "Google" to "https://www.google.com/search?q=%s",
        "Bing" to "https://www.bing.com/search?q=%s",
        "DuckDuckGo" to "https://duckduckgo.com/?q=%s",
        "Yahoo" to "https://search.yahoo.com/search?p=%s",
        "Brave Search" to "https://search.brave.com/search?q=%s",
        "Ecosia" to "https://www.ecosia.org/search?q=%s",
        "Startpage" to "https://www.startpage.com/sp/search?query=%s",
        "Qwant" to "https://www.qwant.com/?q=%s",
        "Yandex" to "https://yandex.com/search/?text=%s"
    )
    private var selectedEngine: String
        get() = prefs.getString("search_engine", "Google") ?: "Google"
        set(value) { prefs.edit().putString("search_engine", value).apply() }
    private var tabCount = 1
    private val red = Color.rgb(250, 45, 70)
    private val bg = Color.rgb(13, 14, 18)
    private val panel = Color.rgb(26, 27, 33)
    private val prefs by lazy { getSharedPreferences("gx", MODE_PRIVATE) }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(14, 12, 14, 8)
        }
        header.addView(TextView(this).apply {
            text = "◉  OPERA GX"
            setTextColor(red); textSize = 19f; typeface = Typeface.DEFAULT_BOLD
        }, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(action("⋮") { showMenu() })
        root.addView(header)

        val addressRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 4, 12, 10)
        }
        address = EditText(this).apply {
            setSingleLine(true); textSize = 15f; setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY); hint = "Search or enter address"
            setPadding(14, 10, 14, 10); setBackgroundColor(panel)
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO) { navigate(text.toString()); true } else false
            }
        }
        addressRow.addView(address, LinearLayout.LayoutParams(0, 48, 1f))
        engineButton = TextView(this).apply {
            text = selectedEngine + " ▾"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(9, 12, 9, 12)
            setBackgroundColor(panel)
            setOnClickListener { chooseSearchEngine() }
        }
        addressRow.addView(engineButton)
        addressRow.addView(action("➜") { navigate(address.text.toString()) })
        root.addView(addressRow)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; progressTintList = android.content.res.ColorStateList.valueOf(red)
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, 3))

        home = buildHome()
        root.addView(home, LinearLayout.LayoutParams(-1, 0, 1f))

        browser = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        web = WebView(this).apply {
            setBackgroundColor(bg)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.safeBrowsingEnabled = true
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    progress.visibility = View.VISIBLE
                    if (url != null) address.setText(url)
                }
                override fun onPageFinished(view: WebView?, url: String?) {
                    progress.visibility = View.GONE
                    if (url != null) address.setText(url)
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progress.progress = newProgress
                    if (newProgress >= 100) progress.visibility = View.GONE
                }
            }
        }
        browser.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f))

        browser.visibility = View.GONE
        root.addView(bottomBar())
        setContentView(root)
    }

    private fun buildHome(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 38, 22, 20); setBackgroundColor(bg)
            addView(TextView(this@MainActivity).apply {
                text = "GX"; textSize = 58f; typeface = Typeface.DEFAULT_BOLD
                setTextColor(red); gravity = Gravity.CENTER
            })
            addView(TextView(this@MainActivity).apply {
                text = "YOUR BROWSER. YOUR RULES."; textSize = 13f
                setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
            })
            val grid = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL }
            val sites = listOf(
                listOf("YouTube" to "https://m.youtube.com", "Twitch" to "https://m.twitch.tv"),
                listOf("Google" to "https://google.com", "GitHub" to "https://github.com")
            )
            sites.forEach { row ->
                val line = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.HORIZONTAL }
                row.forEach { (name, url) ->
                    val tile = TextView(this@MainActivity).apply {
                        text = "\n$name\n"; textSize = 17f; gravity = Gravity.CENTER
                        setTextColor(Color.WHITE); setBackgroundColor(panel)
                        setOnClickListener { navigate(url) }
                    }
                    val lp = LinearLayout.LayoutParams(0, 100, 1f).apply { setMargins(5, 8, 5, 8) }
                    line.addView(tile, lp)
                }
                grid.addView(line)
            }
            addView(grid)
            addView(TextView(this@MainActivity).apply {
                text = "Fast access • GX-inspired dark mode"; textSize = 12f
                setTextColor(Color.GRAY); gravity = Gravity.CENTER
            })
        }
    }

    private fun bottomBar(): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
        setPadding(4, 6, 4, 8); setBackgroundColor(panel)
        addView(navButton("‹") { if (browser.visibility == View.VISIBLE && web.canGoBack()) web.goBack() else showHome() })
        addView(navButton("›") { if (browser.visibility == View.VISIBLE && web.canGoForward()) web.goForward() })
        addView(navButton("⌂") { showHome() })
        addView(navButton("＋") { tabCount++; Toast.makeText(this@MainActivity, "New tab UI: $tabCount", Toast.LENGTH_SHORT).show(); showHome() })
        addView(navButton("☆") { bookmark() })
    }

    private fun navButton(label: String, click: () -> Unit) = TextView(this).apply {
        text = label; textSize = 25f; gravity = Gravity.CENTER
        setTextColor(Color.WHITE); setPadding(14, 4, 14, 4); setOnClickListener { click() }
    }

    private fun action(label: String, click: () -> Unit) = TextView(this).apply {
        text = label; textSize = 22f; gravity = Gravity.CENTER
        setTextColor(red); setPadding(12, 8, 12, 8); setOnClickListener { click() }
    }

    private fun navigate(raw: String) {
        val value = raw.trim()
        if (value.isEmpty()) return
        val url = when {
            value.startsWith("https://") || value.startsWith("http://") -> value
            value.contains(".") && !value.contains(" ") -> "https://$value"
            else -> (engines[selectedEngine] ?: engines["Google"]!!).replace("%s", java.net.URLEncoder.encode(value, "UTF-8"))
        }
        home.visibility = View.GONE
        browser.visibility = View.VISIBLE
        web.loadUrl(url)
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(address.windowToken, 0)
    }

    private fun chooseSearchEngine() {
        val names = engines.keys.toTypedArray()
        android.app.AlertDialog.Builder(this)
            .setTitle("Choose search engine")
            .setSingleChoiceItems(names, names.indexOf(selectedEngine).coerceAtLeast(0)) { dialog, which ->
                selectedEngine = names[which]
                engineButton.text = selectedEngine + " ▾"
                dialog.dismiss()
                Toast.makeText(this, "$selectedEngine selected", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showHome() {
        browser.visibility = View.GONE
        home.visibility = View.VISIBLE
        address.setText("")
    }

    private fun bookmark() {
        val url = web.url ?: return
        val old = prefs.getString("bookmarks", "") ?: ""
        prefs.edit().putString("bookmarks", (old + "\n" + url).trim()).apply()
        Toast.makeText(this, "Bookmark saved", Toast.LENGTH_SHORT).show()
    }

    private fun showMenu() {
        val items = arrayOf("Search engine", "Bookmarks", "GX settings", "Reload", "Home")
        android.app.AlertDialog.Builder(this)
            .setTitle("Opera GX")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> chooseSearchEngine()
                    1 -> {
                        val saved = prefs.getString("bookmarks", "") ?: ""
                        val urls = saved.lines().filter { it.isNotBlank() }.distinct()
                        if (urls.isEmpty()) Toast.makeText(this, "No bookmarks yet", Toast.LENGTH_SHORT).show()
                        else android.app.AlertDialog.Builder(this).setTitle("Bookmarks")
                            .setItems(urls.toTypedArray()) { _, index -> navigate(urls[index]) }.show()
                    }
                    2 -> android.app.AlertDialog.Builder(this).setTitle("GX settings")
                        .setMessage("Dark GX theme is enabled. Safe Browsing is enabled in Android WebView. More GX controls will be added in later versions.")
                        .setPositiveButton("OK", null).show()
                    3 -> if (browser.visibility == View.VISIBLE) web.reload()
                    4 -> showHome()
                }
            }.show()
    }

    override fun onBackPressed() {
        if (browser.visibility == View.VISIBLE && web.canGoBack()) web.goBack() else showHome()
    }
}
