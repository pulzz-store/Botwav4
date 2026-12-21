package id.pulzzstore.asistenjp

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.text.TextUtils
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import id.pulzzstore.asistenjp.core.Prefs
import id.pulzzstore.asistenjp.core.ProductMatcher
import id.pulzzstore.asistenjp.core.ServiceState
import id.pulzzstore.asistenjp.service.FloatingOverlayService
import id.pulzzstore.asistenjp.service.JpAccessibilityService

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs

    private lateinit var badgeAccessibility: TextView
    private lateinit var badgeOverlay: TextView
    private lateinit var badgeBattery: TextView
    private lateinit var badgeNotif: TextView
    private lateinit var tvLiveStatus: TextView

    private lateinit var cbSimulationMode: CheckBox
    private lateinit var cbStartInArchive: CheckBox
    private lateinit var cbUseCurrentScreen: CheckBox
    private lateinit var cbSkipGroups: CheckBox
    private lateinit var cbSendJpPrefix: CheckBox
    private lateinit var cbKeepScreenOn: CheckBox
    private lateinit var btnToggleRun: Button
    private lateinit var btnToggleOverlay: Button

    private lateinit var tvStatsSummary: TextView
    private lateinit var tvKnownAdmins: TextView
    private lateinit var etBlacklist: EditText

    private lateinit var etSampleMessage: EditText
    private lateinit var tvMatchResult: TextView

    private lateinit var etSellerPhones: EditText
    private lateinit var etFormatMarkers: EditText
    private lateinit var etHardBlocked: EditText
    private lateinit var etJpPrefixText: EditText
    private lateinit var etBatchLimit: EditText
    private lateinit var etMaxDailyForwards: EditText
    private lateinit var etMinDelay: EditText
    private lateinit var etMaxDelay: EditText
    private lateinit var etRestInterval: EditText
    private lateinit var etRestDuration: EditText
    private lateinit var etMaxScrollUp: EditText
    private lateinit var etMaxProducts: EditText
    private lateinit var etCacheDays: EditText
    private lateinit var tvLogs: TextView

    private val stateListener: () -> Unit = {
        runOnUiThread { refreshUi() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = Prefs(this)
        bindViews()
        loadFields()
        setupActions()
        refreshUi()
    }

    override fun onResume() {
        super.onResume()
        ServiceState.addListener(stateListener)
        refreshUi()
    }

    override fun onPause() {
        ServiceState.removeListener(stateListener)
        super.onPause()
    }

    private fun bindViews() {
        badgeAccessibility = findViewById(R.id.badgeAccessibility)
        badgeOverlay = findViewById(R.id.badgeOverlay)
        badgeBattery = findViewById(R.id.badgeBattery)
        badgeNotif = findViewById(R.id.badgeNotif)
        tvLiveStatus = findViewById(R.id.tvLiveStatus)

        cbSimulationMode = findViewById(R.id.cbSimulationMode)
        cbStartInArchive = findViewById(R.id.cbStartInArchive)
        cbUseCurrentScreen = findViewById(R.id.cbUseCurrentScreen)
        cbSkipGroups = findViewById(R.id.cbSkipGroups)
        cbSendJpPrefix = findViewById(R.id.cbSendJpPrefix)
        cbKeepScreenOn = findViewById(R.id.cbKeepScreenOn)
        btnToggleRun = findViewById(R.id.btnToggleRun)
        btnToggleOverlay = findViewById(R.id.btnToggleOverlay)

        tvStatsSummary = findViewById(R.id.tvStatsSummary)
        tvKnownAdmins = findViewById(R.id.tvKnownAdmins)
        etBlacklist = findViewById(R.id.etBlacklist)

        etSampleMessage = findViewById(R.id.etSampleMessage)
        tvMatchResult = findViewById(R.id.tvMatchResult)

        etSellerPhones = findViewById(R.id.etSellerPhones)
        etFormatMarkers = findViewById(R.id.etFormatMarkers)
        etHardBlocked = findViewById(R.id.etHardBlocked)
        etJpPrefixText = findViewById(R.id.etJpPrefixText)
        etBatchLimit = findViewById(R.id.etBatchLimit)
        etMaxDailyForwards = findViewById(R.id.etMaxDailyForwards)
        etMinDelay = findViewById(R.id.etMinDelay)
        etMaxDelay = findViewById(R.id.etMaxDelay)
        etRestInterval = findViewById(R.id.etRestInterval)
        etRestDuration = findViewById(R.id.etRestDuration)
        etMaxScrollUp = findViewById(R.id.etMaxScrollUp)
        etMaxProducts = findViewById(R.id.etMaxProducts)
        etCacheDays = findViewById(R.id.etCacheDays)
        tvLogs = findViewById(R.id.tvLogs)
    }

    private fun loadFields() {
        cbSimulationMode.isChecked = prefs.simulationMode
        cbStartInArchive.isChecked = prefs.startInArchive
        cbUseCurrentScreen.isChecked = prefs.useCurrentScreen
        cbSkipGroups.isChecked = prefs.skipGroupChats
        cbSendJpPrefix.isChecked = prefs.sendJpPrefix
        cbKeepScreenOn.isChecked = prefs.keepScreenOn

        etBlacklist.setText(prefs.blacklistCsv)
        etSellerPhones.setText(prefs.sellerPhonesCsv)
        etFormatMarkers.setText(prefs.formatMarkersCsv)
        etHardBlocked.setText(prefs.hardBlockedCsv)
        etJpPrefixText.setText(prefs.jpPrefixText)
        etBatchLimit.setText(prefs.batchAdminLimit.toString())
        etMaxDailyForwards.setText(prefs.maxDailyForwards.toString())
        etMinDelay.setText(prefs.minDelaySec.toString())
        etMaxDelay.setText(prefs.maxDelaySec.toString())
        etRestInterval.setText(prefs.restIntervalMin.toString())
        etRestDuration.setText(prefs.restDurationMin.toString())
        etMaxScrollUp.setText(prefs.maxScrollUpPerChat.toString())
        etMaxProducts.setText(prefs.maxProductsPerAdmin.toString())
        etCacheDays.setText(prefs.nonAdminCacheDays.toString())
    }

    @SuppressLint("BatteryLife")
    private fun setupActions() {
        findViewById<Button>(R.id.btnOpenAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.btnOpenOverlay).setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }

        findViewById<Button>(R.id.btnOpenBattery).setOnClickListener {
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                runCatching {
                    startActivity(
                        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                            data = Uri.parse("package:$packageName")
                        }
                    )
                }.onFailure {
                    startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                }
            } else {
                Toast.makeText(this, "Sudah tanpa pembatasan baterai.", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnRequestNotif).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 201)
                }
            }
            refreshUi()
            Toast.makeText(this, "Status izin diperbarui.", Toast.LENGTH_SHORT).show()
        }

        cbSimulationMode.setOnCheckedChangeListener { _, checked ->
            prefs.simulationMode = checked
            prefs.appendLog("Mode: ${if (checked) "Simulasi (aman)" else "Aktif (real forward)"}.")
            refreshUi()
        }
        cbStartInArchive.setOnCheckedChangeListener { _, checked -> prefs.startInArchive = checked }
        cbUseCurrentScreen.setOnCheckedChangeListener { _, checked -> prefs.useCurrentScreen = checked }
        cbSkipGroups.setOnCheckedChangeListener { _, checked -> prefs.skipGroupChats = checked }
        cbSendJpPrefix.setOnCheckedChangeListener { _, checked -> prefs.sendJpPrefix = checked }
        cbKeepScreenOn.setOnCheckedChangeListener { _, checked -> prefs.keepScreenOn = checked }

        btnToggleRun.setOnClickListener {
            if (!isAccessibilityEnabled()) {
                Toast.makeText(this, "Aktifkan Izin Aksesibilitas dulu.", Toast.LENGTH_SHORT).show()
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                return@setOnClickListener
            }
            if (Settings.canDrawOverlays(this) && !ServiceState.isOverlayVisible) {
                ContextCompat.startForegroundService(this, Intent(this, FloatingOverlayService::class.java))
            }
            val svc = JpAccessibilityService.instance
            if (prefs.isRunning) {
                svc?.stopAutomation("Dijeda manual")
                if (svc == null) prefs.isRunning = false
            } else {
                if (svc != null) {
                    svc.startAutomation()
                } else {
                    Toast.makeText(this, "Tunggu sebentar layanan Aksesibilitas siap...", Toast.LENGTH_SHORT).show()
                }
            }
            refreshUi()
        }

        btnToggleOverlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Aktifkan izin Overlay dulu.", Toast.LENGTH_SHORT).show()
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                return@setOnClickListener
            }
            val svcIntent = Intent(this, FloatingOverlayService::class.java)
            if (ServiceState.isOverlayVisible) stopService(svcIntent)
            else ContextCompat.startForegroundService(this, svcIntent)
        }

        findViewById<Button>(R.id.btnResetToday).setOnClickListener {
            prefs.resetTodayCheckpoint()
            ServiceState.batchAdminsDone = 0
            prefs.appendLog("Checkpoint hari ini direset (siap ulang dari atas).")
            ServiceState.notifyChanged()
            refreshUi()
        }

        findViewById<Button>(R.id.btnClearNonAdmin).setOnClickListener {
            prefs.clearNonAdminCache()
            prefs.appendLog("Cache buyer di-skip dihapus.")
            refreshUi()
        }

        findViewById<Button>(R.id.btnPresetKeyy).setOnClickListener {
            etSampleMessage.setText(
                "JASA JUAL AKUN BY KEYY STORE RIELL\n[ BUKAN AKUN ADMIN - TITIPAN MEMBER ]\nMC / REKBER : KEYY STORE RIELL\nNama SELLER : pulzzstore\nHARGA : SERBA 3K\nSPEK : APK JASUN 3K, APK NOKOS 3K, APK QR NO KTP 3K, PIXLEB PREMIUM 3K\nNO SELLER : 087869293876\nWAJIB REKBER ADMIN KEYY STORE RIELL\nNO REKBER = AUTO SCAM"
            )
            runMatcherTest()
        }

        findViewById<Button>(R.id.btnPresetSen17).setOnClickListener {
            etSampleMessage.setText(
                "FORMAT JP/JASPOST AKUN SEN17 STORE\nBUKAN AKUN ADMIN\nNEED/JUAL : JUAL\nAKUN : JASA SUNTIK SOSMED KUALITAS PREMIUM\nSPEK : SUNTIK IG, TT, SALURAN WA, DAN SOSMED LAINNYA\nHARGA : HARGA MULAI DARI 5K AJA\nMC : [SEN17 STORE]\nNOMER: 087869293876"
            )
            runMatcherTest()
        }

        findViewById<Button>(R.id.btnPresetBuyer).setOnClickListener {
            etSampleMessage.setText("Bang mau tanya masih ready? Berapa harga 500 followers?")
            runMatcherTest()
        }

        findViewById<Button>(R.id.btnTestMatch).setOnClickListener { runMatcherTest() }
        findViewById<Button>(R.id.btnSaveSettings).setOnClickListener { saveSettings() }

        findViewById<TextView>(R.id.btnClearLogs).setOnClickListener {
            prefs.clearLogs()
            refreshUi()
        }
    }

    private fun runMatcherTest() {
        val sample = etSampleMessage.text?.toString().orEmpty()
        val res = ProductMatcher.evaluate(
            rawText = sample,
            sellerPhones = prefs.csvToList(etSellerPhones.text?.toString() ?: prefs.sellerPhonesCsv),
            formatMarkers = prefs.csvToList(etFormatMarkers.text?.toString() ?: prefs.formatMarkersCsv),
            hardBlockedKeywords = prefs.csvToList(etHardBlocked.text?.toString() ?: prefs.hardBlockedCsv)
        )
        val badge = if (res.matched) "LOLOS" else "SKIP"
        tvMatchResult.text =
            "Hasil: $badge\nProduk: ${res.productKey}\nNo: ${res.matchedPhone.ifBlank { "-" }}\nKeterangan: ${res.reason}"
    }

    private fun saveSettings() {
        prefs.blacklistCsv = etBlacklist.text.toString()
        prefs.sellerPhonesCsv = etSellerPhones.text.toString()
        prefs.formatMarkersCsv = etFormatMarkers.text.toString()
        prefs.hardBlockedCsv = etHardBlocked.text.toString()
        prefs.jpPrefixText = etJpPrefixText.text.toString()
        prefs.batchAdminLimit = etBatchLimit.text.toString().toIntOrNull() ?: 40
        prefs.maxDailyForwards = etMaxDailyForwards.text.toString().toIntOrNull() ?: 400
        prefs.minDelaySec = etMinDelay.text.toString().toIntOrNull() ?: 8
        prefs.maxDelaySec = etMaxDelay.text.toString().toIntOrNull() ?: 15
        prefs.restIntervalMin = etRestInterval.text.toString().toIntOrNull() ?: 10
        prefs.restDurationMin = etRestDuration.text.toString().toIntOrNull() ?: 3
        prefs.maxScrollUpPerChat = etMaxScrollUp.text.toString().toIntOrNull() ?: 6
        prefs.maxProductsPerAdmin = etMaxProducts.text.toString().toIntOrNull() ?: 3
        prefs.nonAdminCacheDays = etCacheDays.text.toString().toIntOrNull() ?: 7

        loadFields()
        prefs.appendLog("Pengaturan disimpan (Batch ${prefs.batchAdminLimit}, Fwd maks ${prefs.maxDailyForwards}, Jeda ${prefs.minDelaySec}-${prefs.maxDelaySec}d).")
        Toast.makeText(this, "Pengaturan disimpan.", Toast.LENGTH_SHORT).show()
        refreshUi()
    }

    private fun refreshUi() {
        val a11yOk = isAccessibilityEnabled()
        val overlayOk = Settings.canDrawOverlays(this)
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        val batteryOk = pm.isIgnoringBatteryOptimizations(packageName)
        val notifOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true

        updateBadge(badgeAccessibility, a11yOk, "AKTIF", "NONAKTIF")
        updateBadge(badgeOverlay, overlayOk, "AKTIF", "NONAKTIF")
        updateBadge(badgeBattery, batteryOk, "AMAN", "BATAS")
        updateBadge(badgeNotif, notifOk, "AKTIF", "BELUM")

        val modeLabel = if (prefs.simulationMode) "Simulasi" else "Aktif"
        tvLiveStatus.text =
            "Status: ${ServiceState.statusText} ($modeLabel)\nBatch sesi: ${ServiceState.batchAdminsDone}/${prefs.batchAdminLimit} · Admin hari ini: ${prefs.getAdminsDoneTodayCount()} · Fwd: ${prefs.getTodayForwards()}/${prefs.maxDailyForwards}"

        val admins = prefs.getKnownAdmins()
        val blCount = prefs.csvToList(prefs.blacklistCsv).size
        tvStatsSummary.text = "Admin: ${admins.size} · Buyer di-skip: ${prefs.getNonAdminCacheCount()} · Blacklist: $blCount"
        tvKnownAdmins.text = if (admins.isEmpty()) {
            "Belum ada admin terdeteksi. Saat Mulai berjalan, bot otomatis mencatat semua admin JP."
        } else {
            admins.take(40).joinToString("\n") { a ->
                val done = if (prefs.isAdminDoneToday(a.key)) "✓" else "·"
                val prod = a.products.joinToString(",").ifBlank { "-" }
                "$done ${a.displayName} [$prod] (${a.totalForwards}x)"
            }
        }

        btnToggleRun.text = if (prefs.isRunning) "Jeda" else "Mulai"
        btnToggleOverlay.text = if (ServiceState.isOverlayVisible) "Tutup Overlay" else "Buka Overlay"
        tvLogs.text = prefs.getLogsText()
    }

    private fun updateBadge(view: TextView, ok: Boolean, okText: String, failText: String) {
        view.text = if (ok) okText else failText
        view.setBackgroundResource(if (ok) R.drawable.bg_badge_ok else R.drawable.bg_badge_off)
        view.setTextColor(ContextCompat.getColor(this, if (ok) R.color.accent_emerald else R.color.accent_red))
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expected = "$packageName/${JpAccessibilityService::class.java.canonicalName}"
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabled)
        while (splitter.hasNext()) {
            if (splitter.next().equals(expected, ignoreCase = true)) return true
        }
        return false
    }
}
