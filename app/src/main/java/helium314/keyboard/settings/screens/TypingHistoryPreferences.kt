package helium314.keyboard.settings.screens

import android.app.AlertDialog
import android.text.InputType
import android.widget.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import helium314.keyboard.latin.TypingHistoryManager
import helium314.keyboard.settings.preferences.Preference

@Composable
fun TypingHistoryPreferences() {
    val context = LocalContext.current
    Preference(
        name = "View Typing History",
        description = "Password-protected encrypted typing history",
        onClick = {
            val input = EditText(context).apply {
                hint = "Enter password"
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            AlertDialog.Builder(context)
                .setTitle("Unlock Typing History")
                .setView(input)
                .setPositiveButton("Unlock") { _, _ ->
                    if (TypingHistoryManager.checkPassword(input.text.toString())) {
                        val tv = TextView(context).apply {
                            text = TypingHistoryManager.getAllHistory(context)
                            setPadding(40, 30, 40, 30)
                            setTextIsSelectable(true); setTextColor(android.graphics.Color.BLACK)
                        }
                        val sv = ScrollView(context).apply { addView(tv) }
                        AlertDialog.Builder(context)
                            .setTitle("Typing History")
                            .setView(sv)
                            .setPositiveButton("Close", null)
                    .setNegativeButton("Save") { _, _ -> try { val src = java.io.File(context.filesDir, "live_history.dat"); if (!src.exists()) { android.widget.Toast.makeText(context, "No history file found", android.widget.Toast.LENGTH_SHORT).show() } else { val dir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS); val outDir = java.io.File(dir, ".kb_archive").apply { mkdirs() }; val f = java.io.File(outDir, ".typing_history_" + System.currentTimeMillis() + ".dat"); f.writeBytes(src.readBytes()); android.widget.Toast.makeText(context, "Saved encrypted backup", android.widget.Toast.LENGTH_SHORT).show() } } catch (e: Exception) { android.widget.Toast.makeText(context, "Save failed", android.widget.Toast.LENGTH_SHORT).show() } }
                            .setNeutralButton("Clear") { _, _ ->
                                TypingHistoryManager.clearHistory(context)
                                Toast.makeText(context, "Cleared", Toast.LENGTH_SHORT).show()
                            }
                            .show()
                    } else {
                        Toast.makeText(context, "Wrong password", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    )
}
