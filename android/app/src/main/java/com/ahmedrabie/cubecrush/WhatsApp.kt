package com.ahmedrabie.cubecrush

import android.content.Context
import android.content.Intent
import android.net.Uri

/** Opens WhatsApp with the crushing message already written. The person picks the chats and presses Send. */
object WhatsApp {
    private val apps = listOf("com.whatsapp", "com.whatsapp.w4b")

    /** Share sheet inside WhatsApp: groups and people can be picked together. */
    fun shareIntent(text: String): Intent =
        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun send(c: Context, text: String, phone: String = "") {
        if (phone.isNotBlank()) {
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=" + Uri.encode(text))
            for (p in apps) {
                try { c.startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage(p).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return } catch (_: Exception) {}
            }
            try { c.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
            return
        }
        for (p in apps) {
            try { c.startActivity(shareIntent(text).setPackage(p)); return } catch (_: Exception) {}
        }
        try { c.startActivity(Intent.createChooser(shareIntent(text), "Send with").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
    }

    /** For a notification button: goes straight to WhatsApp's share sheet when it is installed. */
    fun pendingTarget(c: Context, text: String): Intent {
        for (p in apps) {
            val i = shareIntent(text).setPackage(p)
            if (i.resolveActivity(c.packageManager) != null) return i
        }
        return Intent.createChooser(shareIntent(text), "Send with").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
