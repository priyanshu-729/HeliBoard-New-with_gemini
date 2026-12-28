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
