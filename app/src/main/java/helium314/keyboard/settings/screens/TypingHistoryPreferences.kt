package helium314.keyboard.settings.screens

import android.app.AlertDialog
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import helium314.keyboard.latin.TypingHistoryManager
import helium314.keyboard.settings.preferences.Preference

@Composable
fun TypingHistoryPreferences() {
    val context = LocalContext.current

    Preference(
        name = "View Typing History",
        description = "Password-protected live typing history",
        onClick = {
            val input = EditText(context)
            input.hint = "Enter Password"
            AlertDialog.Builder(context)
                .setTitle("Unlock Typing History")
                .setView(input)
                .setPositiveButton("Unlock") { _, _ ->
                    if (TypingHistoryManager.checkPassword(input.text.toString())) {
                        val tv = TextView(context)
                        tv.text = TypingHistoryManager.getAllHistory(context)
                        tv.setPadding(40, 30, 40, 30)
                        val sv = ScrollView(context)
                        sv.addView(tv)
                        AlertDialog.Builder(context)
                            .setTitle("Typing History")
                            .setView(sv)
                            .setPositiveButton("Close", null)
                            .setNegativeButton("Clear") { _, _ ->
                                TypingHistoryManager.clearHistory(context)
                                Toast.makeText(context, "History Cleared", Toast.LENGTH_SHORT).show()
                            }
                            .show()
                    } else {
                        Toast.makeText(context, "Wrong Password!", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    )

    Preference(
        name = "Save Encrypted File",
        description = "Save AES-256 backup in Downloads/.kb_archive",
        onClick = {
            val input = EditText(context)
            input.hint = "Enter Password"
            AlertDialog.Builder(context)
                .setTitle("Save Encrypted Backup")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    if (TypingHistoryManager.checkPassword(input.text.toString())) {
                        val f = TypingHistoryManager.saveEncryptedBackup(context, false)
                        val msg = if (f != null) "Saved: ${f.name}" else "No history to save!"
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Wrong Password!", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    )
}
