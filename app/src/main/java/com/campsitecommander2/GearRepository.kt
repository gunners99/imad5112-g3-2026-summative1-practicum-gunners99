package com.campsitecommander2
/**
 * GearRepository
 *
 * Acts as the single source of truth for all camping-gear data.
 * Uses PARALLEL ARRAYS so that index N always refers to the same item
 * across every array.
 *
 * itemNames[i] – human-readable item name
 * categories[i] – category label (Shelter / Cooking / First Aid / etc.)
 * quantities[i] – how many units are packed
 * notes[i] – packing tip or comment for that item
 * packed[i] – whether the item has been ticked off the checklist
 *
 * All arrays are backed by ArrayDeque so we can append new items at runtime.
 */
object GearRepository {
    // ── Parallel arrays (pre-loaded with sample data) ────────────────────────
    val itemNames = ArrayDeque<String>()
    val categories = ArrayDeque<String>()
    val quantities = ArrayDeque<Int>()
    val notes = ArrayDeque<String>()
    val packed = ArrayDeque<Boolean>()
    // ── Available category labels ────────────────────────────────────────────
    val categoryList = listOf(
        "Shelter",
        "Cooking",
        "First Aid",
        "Clothing",
        "Navigation",
        "Lighting",
        "Water",
        "Food",
        "Tools",
        "Hygiene"
    )
    // ── Serial number prefix (creative presentation) ─────────────────────────
// Each item gets a display serial like "CC-001", "CC-002", …
    fun serialFor(index: Int): String = "CC-%03d".format(index + 1)
    // ── Sample data initialisation ───────────────────────────────────────────
    init {
        loadSampleData()
    }
    private fun loadSampleData() {
// ---- Shelter --------------------------------------------------------
        add("Dome Tent (3-person)", "Shelter", 1, "Stake all 4 corners even on calm nights — wind picks up fast.")
        add("Sleeping Bag (-5°C)", "Shelter", 2, "Air out for 30 min before use; stuff sack compresses to fist size.")
        add("Tarpaulin 4×3 m", "Shelter", 1, "Doubles as ground sheet or emergency rain fly.")
        add("Tent Repair Kit", "Shelter", 1, "Seam sealer + spare poles + patches. Check expiry date.")
// ---- Cooking --------------------------------------------------------
        add("Camp Stove (gas)", "Cooking", 1, "Test igniter at home; carry a backup lighter.")
        add("Gas Canister 450 g", "Cooking", 2, "1 canister ≈ 3 days cooking for 2 people.")
        add("Pot Set (2-piece)", "Cooking", 1, "Nesting lids double as plates. Hand-wash only.")
        add("Spork Set", "Cooking", 4, "Titanium sporks are lightest. One per person + 1 spare.")
        add("Cutting Board", "Cooking", 1, "Flexible silicone board rolls up into the pot.")
// ---- First Aid -------------------------------------------------------
        add("First Aid Kit", "First Aid", 1, "Check contents monthly; replace expired items.")
        add("Blister Plasters", "First Aid", 10,"Apply before the blister forms — prevention beats cure.")
        add("Insect Repellent", "First Aid", 2, "DEET ≥ 20% for tick protection.")
        add("Sunscreen SPF 50+", "First Aid", 1, "Reapply every 2 h; water-resistant formula recommended.")
// ---- Clothing -------------------------------------------------------
        add("Moisture-Wicking Shirt","Clothing", 2, "Merino wool resists odour for multi-day trips.")
        add("Waterproof Jacket", "Clothing", 1, "Layer over fleece mid-layer for cold/wet conditions.")
        add("Hiking Boots", "Clothing", 1, "Break in at least 2 weeks before the trip.")
        add("Wool Beanie", "Clothing", 1, "70% of body heat is lost through the head.")
// ---- Navigation -----------------------------------------------------
        add("Topographic Map", "Navigation",1, "Laminate or store in a zip-lock bag to waterproof it.")
        add("Compass", "Navigation",1, "Calibrate against a known bearing before departure.")
        add("GPS Device", "Navigation",1, "Download offline maps; carry spare AAA batteries.")
// ---- Lighting -------------------------------------------------------
        add("Headlamp (400 lm)", "Lighting", 2, "Red-light mode preserves night vision in camp.")
        add("Lantern (solar)", "Lighting", 1, "Hang from tent loop; recharges during the day.")
        add("Spare Batteries AA", "Lighting", 6, "Store in a cool, dry place to maintain charge.")
// ---- Water ----------------------------------------------------------
        add("Water Filter (Sawyer)", "Water", 1, "Back-flush after every trip to extend filter life.")
        add("Water Bottle 1 L", "Water", 2, "Insulated stainless bottles prevent taste contamination.")
        add("Hydration Bladder 3 L", "Water", 1, "Clean with a brush and baking soda after each use.")
// ---- Food -----------------------------------------------------------
        add("Freeze-Dried Meals", "Food", 6, "Add 250 ml boiling water; stir and wait 10 minutes.")
        add("Trail Mix (500 g)", "Food", 3, "High-calorie snack; aim for 100 g per person per day.")
        add("Energy Bars", "Food", 8, "Store away from chocolate to prevent melting.")
// ---- Tools ----------------------------------------------------------
        add("Multi-Tool", "Tools", 1, "Keep clean and lightly oiled; check lock mechanism.")
        add("Duct Tape (mini roll)", "Tools", 1, "Wrap around a water bottle to save space.")
        add("Paracord (10 m)", "Tools", 2, "550 lb rating; handy for bear bags and clothes lines.")
// ---- Hygiene --------------------------------------------------------
        add("Biodegradable Soap", "Hygiene", 1, "Use at least 60 m from any water source.")
        add("Hand Sanitiser", "Hygiene", 2, "Essential before every meal; 60% alcohol minimum.")
        add("Trowel (camp)", "Hygiene", 1, "Dig cat-holes 15 cm deep, 60 m from water/trails.")
    }
// ── Public helpers ───────────────────────────────────────────────────────
    /** Add a new item to all parallel arrays simultaneously. */
    fun add(name: String, category: String, qty: Int, note: String, isPacked: Boolean = false) {
        itemNames.addLast(name)
        categories.addLast(category)
        quantities.addLast(qty)
        notes.addLast(note)
        packed.addLast(isPacked)
    }
    /** Total number of items across all slots (uses a loop as required). */
    fun totalItemCount(): Int {
        var total = 0
        for (qty in quantities) { // ← explicit loop over quantities array
            total += qty
        }
        return total
    }
    /** Number of unique gear entries (rows in the parallel arrays). */
    fun entryCount(): Int = itemNames.size
    /** Toggle the packed status for an item at [index]. */
    fun togglePacked(index: Int) {
        if (index in 0 until packed.size) {
            packed[index] = !packed[index]
        }
    }
    /** How many entries are currently marked as packed. */
    fun packedCount(): Int {
        var count = 0
        for (isPacked in packed) { // ← loop over packed array
            if (isPacked) count++
        }
        return count
    }
}