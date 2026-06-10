package com.campsitecommander2
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.campsitecommander2.databinding.ActivityMainBinding
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
// Render stats and wire up buttons every time the screen is created
        refreshStats()
        setupButtons()
    }
    // Called when we navigate back from DetailActivity
    override fun onResume() {
        super.onResume()
        refreshStats() // Re-calculate totals in case items were added/toggled
    }
// ── UI helpers ───────────────────────────────────────────────────────────
    /**
     * Refreshes all dynamic labels on the main screen.
     * Uses the loop inside GearRepository.totalItemCount() to tally quantities.
     */
    private fun refreshStats() {
        val totalItems = GearRepository.totalItemCount()
        val entryCount = GearRepository.entryCount()
        val packedCount = GearRepository.packedCount()
        binding.tvTotalItems.text = "Total items packed: $totalItems"
        binding.tvEntryCount.text = "Gear entries: $entryCount"
        binding.tvPackedCount.text = "Checked off: $packedCount / $entryCount"
// Progress bar showing packing completion %
        val progress = if (entryCount > 0) (packedCount * 100) / entryCount else 0
        binding.progressPacking.progress = progress
        binding.tvProgress.text = "Pack progress: $progress%"
    }
    private fun setupButtons() {
// ── "Add Gear" button ────────────────────────────────────────────────
        binding.btnAddGear.setOnClickListener {
            showAddGearDialog()
        }
// ── "View Gear List" button → DetailActivity ─────────────────────────
        binding.btnViewList.setOnClickListener {
            val intent = Intent(this, DetailActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
// ── Packing tip card ──────────────────────────────────────────────────
        binding.btnTip.setOnClickListener {
            showRandomTip()
        }
    }
// ── Add Gear dialog ──────────────────────────────────────────────────────
    /**
     * Multi-step dialog to collect:
     * 1. Item name
     * 2. Category (picked from categoryList)
     * 3. Quantity
     * 4. Notes / packing tip
     */
    private fun showAddGearDialog() {
// --- Step 1: item name ---
        val nameInput = android.widget.EditText(this).apply {
            hint = "e.g. Sleeping Bag"
        }
        AlertDialog.Builder(this, R.style.CampDialog)
            .setTitle("🏕 Add New Gear")
            .setMessage("Enter the item name:")
            .setView(nameInput)
            .setPositiveButton("Next") { _, _ ->
                val name = nameInput.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, "Item name cannot be empty", Toast.LENGTH_SHORT).show()
                } else {
                    pickCategory(name)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    private fun pickCategory(name: String) {
        val categories = GearRepository.categoryList.toTypedArray()
        AlertDialog.Builder(this, R.style.CampDialog)
            .setTitle(" Select Category")
            .setItems(categories) { _, which ->
                val chosenCategory = categories[which]
                pickQuantity(name, chosenCategory)
            }
            .setNegativeButton("Back", null)
            .show()
    }
    private fun pickQuantity(name: String, category: String) {
        val qtyInput = android.widget.EditText(this).apply {
            hint = "e.g. 2"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        AlertDialog.Builder(this, R.style.CampDialog)
            .setTitle(" Quantity")
            .setMessage("How many of \"$name\"?")
            .setView(qtyInput)
            .setPositiveButton("Next") { _, _ ->
                val qtyStr = qtyInput.text.toString().trim()
                val qty = qtyStr.toIntOrNull()
                if (qty == null || qty <= 0) {
                    Toast.makeText(this, "Enter a valid quantity (> 0)", Toast.LENGTH_SHORT).show()
                } else {
                    addNotes(name, category, qty)
                }
            }
            .setNegativeButton("Back", null)
            .show()
    }
    private fun addNotes(name: String, category: String, qty: Int) {
        val noteInput = android.widget.EditText(this).apply {
            hint = "e.g. Check expiry date before packing"
            maxLines = 3
        }
        AlertDialog.Builder(this, R.style.CampDialog)
            .setTitle(" Packing Notes (optional)")
            .setView(noteInput)
            .setPositiveButton("Add Item") { _, _ ->
                val note = noteInput.text.toString().trim()
                GearRepository.add(name, category, qty, note.ifEmpty { "No notes added." })
                refreshStats()
                Toast.makeText(
                    this,
                    " \"$name\" added to your pack!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Back", null)
            .show()
    }
    // ── Random packing tip ───────────────────────────────────────────────────
    private val packingTips = listOf(
        " Always pack a backup light source — batteries fail at the worst times!",
        " Water is life. Carry 2–3 L minimum per person per day.",
        "🗺 Tell someone your route before heading out. Safety first!",
        "🌧 Waterproof everything in zip-lock bags — even in summer.",
        " Dry socks are morale. Pack two extra pairs.",
        " Store food 70 m from your tent in a bear canister or hung cache.",
        " Lithium batteries perform better than alkaline in the cold.",
        " Check your first-aid kit before every trip — not after you need it.",
        " Never wear brand-new boots on a long hike. Break them in first.",
        "🌡 Check the 10-day forecast AND the 1-day forecast — they differ!"
    )
    private fun showRandomTip() {
        val tip = packingTips.random()
        AlertDialog.Builder(this, R.style.CampDialog)
            .setTitle(" Packing Tip")
            .setMessage(tip)
            .setPositiveButton("Got it!", null)
            .show()
    }
}