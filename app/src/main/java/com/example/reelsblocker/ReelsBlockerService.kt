package com.example.reelsblocker

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class ReelsBlockerService : AccessibilityService() {

    companion object {
        @Volatile var lastDump = "Brak danych - otworz najpierw Facebooka."
        private val PACKAGES = setOf("com.facebook.katana", "com.facebook.lite")
        // Jesli blokada nie lapie Reelsow (albo lapie za duzo) - zmien te listy:
        private val CLASS_MARKERS = listOf("reel")
        private val ID_MARKERS = listOf("reel")
        private val TAB_MARKERS = listOf("reels", "rolki", "rolka")
    }

    private var lastAction = 0L
    private var lastScan = 0L

    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastScan < 400) return
        lastScan = now
        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() !in PACKAGES) return
        val why = scan(e, root) ?: return
        if (now - lastAction < 1500) return
        lastAction = now
        if (getSharedPreferences("p", MODE_PRIVATE).getBoolean("dry", true)) {
            Toast.makeText(this, "Wykryto Reels: $why", Toast.LENGTH_SHORT).show()
        } else {
            performGlobalAction(GLOBAL_ACTION_BACK)
        }
    }

    private fun scan(e: AccessibilityEvent, root: AccessibilityNodeInfo): String? {
        var hit: String? = null
        val cls = e.className?.toString().orEmpty()
        if (CLASS_MARKERS.any { cls.contains(it, true) }) hit = "klasa: $cls"
        val dump = StringBuilder("event: $cls\n")
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var count = 0
        while (queue.isNotEmpty() && count < 400) {
            val n = queue.removeFirst()
            count++
            val id = n.viewIdResourceName.orEmpty()
            val desc = n.contentDescription?.toString().orEmpty()
            dump.append("$id | ${n.className} | ${desc.take(60)} | sel=${n.isSelected}\n")
            if (hit == null && ID_MARKERS.any { id.contains(it, true) }) hit = "id: $id"
            if (hit == null && n.isSelected && TAB_MARKERS.any { desc.contains(it, true) }) hit = "karta: $desc"
            for (i in 0 until n.childCount) n.getChild(i)?.let { queue.add(it) }
        }
        lastDump = dump.toString().take(8000)
        return hit
    }

    override fun onInterrupt() {}
}
