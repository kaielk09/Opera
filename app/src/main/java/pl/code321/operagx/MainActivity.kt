package pl.code321.operagx

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import java.net.URLEncoder
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var address: EditText
    private lateinit var home: LinearLayout
    private lateinit var browser: FrameLayout
    private lateinit var progress: ProgressBar
    private lateinit var engineButton: TextView

    private val engines = linkedMapOf(
        "Google" to "https://www.google.com/search?q=%s",
        "Bing" to "https://www.bing.com/search?q=%s",
        "DuckDuckGo" to "https://duckduckgo.com/?q=%s",
        "Brave" to "https://search.brave.com/search?q=%s",
        "Ecosia" to "https://www.ecosia.org/search?q=%s",
        "Startpage" to "https://www.startpage.com/sp/search?query=%s",
        "Qwant" to "https://www.qwant.com/?q=%s",
        "Yahoo" to "https://search.yahoo.com/search?p=%s"
    )

    private val prefs by lazy { getSharedPreferences("gx", MODE_PRIVATE) }
    private var selectedEngine: String
        get() = prefs.getString("search_engine", "Google") ?: "Google"
        set(value) { prefs.edit().putString("search_engine", value).apply() }

    private val bg = Color.rgb(12, 14, 19)
    private val panel = Color.rgb(25, 29, 38)
    private val panel2 = Color.rgb(34, 39, 50)
    private val red = Color.rgb(255, 55, 77)
    private val white = Color.WHITE
    private val muted = Color.rgb(160, 168, 183)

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
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 14, 18, 12)
        }
        header.addView(TextView(this).apply {
            text = "◉  OPERA GX"
            textSize = 21f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(red)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(makeButton("⋮", panel2) { showMenu() })
        root.addView(header)

        val searchPanel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(10, 7, 8, 7)
            setBackgroundColor(panel)
        }
        val searchOuter = LinearLayout(this).apply {
            setPadding(12, 0, 12, 10)
            setBackgroundColor(bg)
        }
        address = EditText(this).apply {
            singleLine = true
            textSize = 15f
            setTextColor(white)
            setHintTextColor(muted)
            hint = "Szukaj lub wpisz adres..."
            setPadding(10, 11, 8, 11)
            setBackgroundColor(Color.TRANSPARENT)
            imeOptions = EditorInfo.IME_ACTION_GO
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_SEARCH) {
                    navigate(address.text.toString())
                    true
                } else false
            }
        }
        searchPanel.addView(address, LinearLayout.LayoutParams(0, 50, 1f))
        engineButton = TextView(this).apply {
            text = selectedEngine + " ▾"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setPadding(10, 12, 10, 12)
            setBackgroundColor(panel2)
            setOnClickListener { chooseSearchEngine() }
        }
        searchPanel.addView(engineButton)
        searchPanel.addView(makeButton("➜", red) { navigate(address.text.toString()) })
        searchOuter.addView(searchPanel)
        root.addView(searchOuter)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(red)
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, 3))

        home = buildHome()
        root.addView(home, LinearLayout.LayoutParams(-1, 0, 1f))

        browser = FrameLayout(this)
        web = WebView(this).apply {
            setBackgroundColor(bg)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.safeBrowsingEnabled = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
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
                override fun onProgressChanged(view: WebView?, value: Int) {
                    progress.progress = value
                    progress.visibility = if (value >= 100) View.GONE else View.VISIBLE
                }
            }
        }
        browser.addView(web, FrameLayout.LayoutParams(-1, -1))
        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f))
        browser.visibility = View.GONE
        root.addView(bottomBar())
        setContentView(root)
    }

    private fun buildHome(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 30, 22, 20)
            setBackgroundColor(bg)
            addView(TextView(this@MainActivity).apply {
                text = "GX"
                textSize = 66f
                typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
                setTextColor(red)
                gravity = Gravity.CENTER
            })
            addView(TextView(this@MainActivity).apply {
                text = "SZYBKO. PRYWATNIE. PO TWOJEMU."
                textSize = 12f
                letterSpacing = 0.12f
                setTextColor(muted)
                gravity = Gravity.CENTER
            })
            addView(TextView(this@MainActivity).apply {
                text = "Twoja przeglądarka"
                textSize = 22f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
                gravity = Gravity.CENTER
                setPadding(0, 28, 0, 8)
            })
            addView(TextView(this@MainActivity).apply {
                text = "Wpisz adres albo wyszukaj cokolwiek na pasku u góry."
                textSize = 13f
                setTextColor(muted)
                gravity = Gravity.CENTER
                setPadding(8, 0, 8, 18)
            })
            val sites = listOf(
                "YouTube" to "https://m.youtube.com",
                "Twitch" to "https://m.twitch.tv",
                "Google" to "https://www.google.com",
                "GitHub" to "https://github.com"
            )
            val grid = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL }
            sites.chunked(2).forEach { pair ->
                val row = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.HORIZONTAL }
                pair.forEach { (name, url) ->
                    val tile = TextView(this@MainActivity).apply {
                        text = "◈\n$name"
                        textSize = 16f
                        gravity = Gravity.CENTER
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(white)
                        setBackgroundColor(panel)
                        setOnClickListener { navigate(url) }
                    }
                    row.addView(tile, LinearLayout.LayoutParams(0, 88, 1f).apply {
                        setMargins(5, 5, 5, 5)
                    })
                }
                grid.addView(row)
            }
            addView(grid)
            addView(TextView(this@MainActivity).apply {
                text = "Wybierz wyszukiwarkę przy pasku adresu  •  ☆ zapisuje zakładki"
                textSize = 11f
                setTextColor(muted)
                gravity = Gravity.CENTER
                setPadding(8, 20, 8, 0)
            })
        }
    }

    private fun bottomBar(): View = LinearLayout(this).apply {
        gravity = Gravity.CENTER
        setPadding(4, 5, 4, 7)
        setBackgroundColor(panel)
        addView(navButton("‹", "Wstecz") {
            if (browser.visibility == View.VISIBLE && web.canGoBack()) web.goBack() else showHome()
        })
        addView(navButton("›", "Dalej") { if (browser.visibility == View.VISIBLE && web.canGoForward()) web.goForward() })
        addView(navButton("⌂", "Start") { showHome() })
        addView(navButton("＋", "Nowa karta") { showHome(); address.requestFocus(); Toast.makeText(this@MainActivity, "Otworzono nową kartę startową", Toast.LENGTH_SHORT).show() })
        addView(navButton("☆", "Zakładka") { bookmark() })
    }

    private fun navButton(label: String, description: String, click: () -> Unit) =
        TextView(this).apply {
            text = label
            contentDescription = description
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(white)
            setPadding(13, 5, 13, 5)
            setOnClickListener { click() }
        }

    private fun makeButton(label: String, color: Int, click: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 20f
        gravity = Gravity.CENTER
        setTextColor(white)
        setPadding(13, 10, 13, 10)
        setBackgroundColor(color)
        setOnClickListener { click() }
    }

    private fun navigate(raw: String) {
        val value = raw.trim()
        if (value.isEmpty()) return
        val urlPattern = Regex("^(https?://)?([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(:[0-9]{1,5})?(/[^ ]*)?$")
        val url = when {
            value.startsWith("https://", true) || value.startsWith("http://", true) -> value
            urlPattern.matches(value) -> "https://$value"
            else -> {
                val template = engines[selectedEngine] ?: engines["Google"]!!
                template.replace("%s", URLEncoder.encode(value, "UTF-8"))
            }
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
            .setTitle("Wyszukiwarka")
            .setSingleChoiceItems(names, names.indexOf(selectedEngine).coerceAtLeast(0)) { dialog, which ->
                selectedEngine = names[which]
                engineButton.text = "$selectedEngine ▾"
                dialog.dismiss()
                Toast.makeText(this, "Wyszukiwarka: $selectedEngine", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Anuluj", null)
            .show()
    }

    private fun showHome() {
        browser.visibility = View.GONE
        home.visibility = View.VISIBLE
        address.setText("")
        progress.visibility = View.GONE
    }

    private fun bookmark() {
        val url = web.url ?: run {
            Toast.makeText(this, "Najpierw otwórz stronę", Toast.LENGTH_SHORT).show()
            return
        }
        val old = prefs.getString("bookmarks", "") ?: ""
        prefs.edit().putString("bookmarks", (old + "\n" + url).trim()).apply()
        Toast.makeText(this, "Dodano zakładkę", Toast.LENGTH_SHORT).show()
    }

    private fun showBookmarks() {
        val saved = prefs.getString("bookmarks", "") ?: ""
        val urls = saved.lines().filter { it.isNotBlank() }.distinct()
        if (urls.isEmpty()) {
            Toast.makeText(this, "Brak zapisanych zakładek", Toast.LENGTH_SHORT).show()
            return
        }
        android.app.AlertDialog.Builder(this).setTitle("Zakładki")
            .setItems(urls.toTypedArray()) { _, index -> navigate(urls[index]) }
            .setNegativeButton("Zamknij", null).show()
    }

    private fun showMenu() {
        val items = arrayOf("Wybierz wyszukiwarkę", "Zakładki", "Odśwież stronę", "Strona startowa", "Informacje")
        android.app.AlertDialog.Builder(this)
            .setTitle("Opera GX")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> chooseSearchEngine()
                    1 -> showBookmarks()
                    2 -> if (browser.visibility == View.VISIBLE) web.reload()
                    3 -> showHome()
                    4 -> android.app.AlertDialog.Builder(this).setTitle("Opera GX style")
                        .setMessage("Niezależna przeglądarka inspirowana ciemnym stylem GX. Strony i wyszukiwanie działają przez Android WebView.")
                        .setPositiveButton("OK", null).show()
                }
            }.show()
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (browser.visibility == View.VISIBLE && web.canGoBack()) web.goBack() else showHome()
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.destroy()
        }
        super.onDestroy()
    }
}
