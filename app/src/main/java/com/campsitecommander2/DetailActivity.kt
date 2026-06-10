package com.campsitecommander2
import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.campsitecommander.databinding.ActivityDetailBinding
import com.campsitecommander.databinding.ItemGearCardBinding
import kotlin.also
import kotlin.apply
import kotlin.io.root
import kotlin.ranges.until

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var adapter: GearAdapter
    private var filterCategory: String = "All"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupRecyclerView()
        setupCategoryFilter()
        setupButtons()
        updateSummaryBar()
    }
    // ── RecyclerView ─────────────────────────────────────────────────────────
    private fun setupRecyclerView() {
        adapter = GearAdapter(filterCategory) { index ->
// Checkbox toggled — update packed status & summary
            GearRepository.togglePacked(index)
            updateSummaryBar()
        }
        binding.rvGearList.apply {
            layoutManager = LinearLayoutManager(this@DetailActivity)
            this.adapter = this@DetailActivity.adapter
        }
    }
    // ── Category spinner filter ───────────────────────────────────────────────
    private fun setupCategoryFilter() {
        val categoryOptions = mutableListOf("All") + GearRepository.categoryList
        val spinnerAdapter = ArrayAdapter(
            this,
            R.layout.simple_spinner_item,
            categoryOptions
        ).also { it.setDropDownViewResource(R.layout.simple_spinner_dropdown_item) }
        binding.spinnerCategory.adapter = spinnerAdapter
        binding.spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                filterCategory = categoryOptions[pos]
                adapter.updateFilter(filterCategory)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }
    // ── Buttons ───────────────────────────────────────────────────────────────
    private fun setupButtons() {
// "Back to Base" navigation button
        binding.btnBackToBase.setOnClickListener {
            finish() // Pop DetailActivity; returns to MainActivity
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }
    // ── Summary bar ──────────────────────────────────────────────────────────
    private fun updateSummaryBar() {
        val total = GearRepository.totalItemCount()
        val entries = GearRepository.entryCount()
        val checked = GearRepository.packedCount()
        binding.tvDetailSummary.text =
            "Total qty: $total | Checked: $checked/$entries"
    }
}
// ═══════════════════════════════════════════════════════════════════════════
// RecyclerView Adapter
// ═══════════════════════════════════════════════════════════════════════════
/**
 * GearAdapter
 *
 * Displays one card per gear entry.
 * Supports category filtering and checkbox toggling.
 */
class GearAdapter(
    private var filterCategory: String,
    private val onCheckedChange: (Int) -> Unit
) : RecyclerView.Adapter<GearAdapter.GearViewHolder>() {
    // Derived list of indices that survive the current category filter
    private var filteredIndices: List<Int> = computeFiltered()
    private fun computeFiltered(): List<Int> {
        val indices = mutableListOf<Int>()
// Loop over all entries — satisfies "use a loop" requirement
        for (i in 0 until GearRepository.entryCount()) {
            if (filterCategory == "All" || GearRepository.categories[i] == filterCategory) {
                indices.add(i)
            }
        }
        return indices
    }
    /** Call after toggling packed status or changing the filter. */
    fun updateFilter(category: String) {
        filterCategory = category
        filteredIndices = computeFiltered()
        notifyDataSetChanged()
    }
    override fun getItemCount(): Int = filteredIndices.size
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GearViewHolder {
        val binding = ItemGearCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GearViewHolder(binding)
    }
    override fun onBindViewHolder(holder: GearViewHolder, position: Int) {
        val realIndex = filteredIndices[position]
        holder.bind(realIndex)
    }
    // ── ViewHolder ────────────────────────────────────────────────────────────
    inner class GearViewHolder(
        private val b: ItemGearCardBinding
    ) : RecyclerView.ViewHolder(b.root) {
        fun bind(index: Int) {
// Serial number: CC-001, CC-002, …
            b.tvSerial.text = GearRepository.serialFor(index)
            b.tvItemName.text = GearRepository.itemNames[index]
            b.tvCategory.text = " ${GearRepository.categories[index]}"
            b.tvQuantity.text = "Qty: ${GearRepository.quantities[index]}"
            b.tvNotes.text = " ${GearRepository.notes[index]}"
// Reflect current packed state without triggering the listener
            b.cbPacked.setOnCheckedChangeListener(null)
            b.cbPacked.isChecked = GearRepository.packed[index]
// Re-attach listener
            b.cbPacked.setOnCheckedChangeListener { _, _ ->
                onCheckedChange(index)
            }
// Dim packed items visually
            b.root.alpha = if (GearRepository.packed[index]) 0.55f else 1.0f
        }
    }
}