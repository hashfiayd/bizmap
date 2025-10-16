package com.example.se.ui

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.se.R
import com.example.se.adapter.HistoryListAdapter
import com.example.se.data.model.LocationHistory
import com.example.se.data.repository.LocationRepository
import com.example.se.viewmodel.MapsViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HisoryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var historyAdapter: HistoryListAdapter
    private lateinit var locationRepository: LocationRepository
    private lateinit var viewModel: MapsViewModel
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<FrameLayout>
    private lateinit var bottomSheetView: FrameLayout
    private lateinit var emptyStateTextView: TextView
    private val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    private val simpleDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private lateinit var chipGroupType: ChipGroup
    private lateinit var chipGroupTime: ChipGroup
    private lateinit var chipGroupCategory: ChipGroup
    private var selectedTypes = mutableListOf<String>()
    private var startDate: Date? = null
    private var endDate: Date? = null
    private var selectedTimeFilter: String? = null
    private var selectedCategories = mutableListOf<String>()
    private var searchQuery: String? = null
    private var originalHistoryList = listOf<LocationHistory>()
    private var filterBottomSheet: BottomSheetDialog? = null
    private var filterView: View? = null
    private var allCategories = listOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locationRepository = LocationRepository(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_data, container, false)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val toolbar = view.findViewById<MaterialToolbar>(R.id.topAppBar)
        toolbar.title = "Riwayat Perubahan Data"
        viewModel = ViewModelProvider(this)[MapsViewModel::class.java]
        recyclerView = view.findViewById(R.id.recyclerView)
        val layoutManager = LinearLayoutManager(requireContext())
        recyclerView.layoutManager = layoutManager
        recyclerView.setItemViewCacheSize(20)
        historyAdapter = HistoryListAdapter { history ->
            showHistoryComparison(history)
        }
        recyclerView.adapter = historyAdapter
        emptyStateTextView = view.findViewById(R.id.emptyStateTextView)
        emptyStateTextView.text = "Belum ada data yang pernah Anda perbarui atau tambahkan"
        bottomSheetView = view.findViewById(R.id.standard_bottom_sheet)
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetView)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        chipGroupType = view.findViewById(R.id.chipGroup1)
        chipGroupTime = view.findViewById(R.id.chipGroup2)
        chipGroupCategory = view.findViewById(R.id.chipGroup3)
        val fabFilter = view.findViewById<View>(R.id.fab_filter)
        fabFilter?.visibility = View.VISIBLE
        fabFilter?.setOnClickListener {
            showFilterDialog()
        }

        view.findViewById<View>(R.id.fab_add)?.visibility = View.GONE
        lifecycleScope.launch(Dispatchers.IO) {
            loadUserHistory()
        }
        setupFilterChips()
    }

    private fun setupFilterChips() {
        chipGroupType.removeAllViews()
        chipGroupTime.removeAllViews()
        chipGroupCategory.removeAllViews()
        if (selectedTypes.isNotEmpty()) {
            selectedTypes.forEach { type ->
                addChip(chipGroupType, getChangeTypeLabel(type), true) {
                    selectedTypes.remove(type)
                    setupFilterChips()
                    applyFilters()
                }
            }
        }
        if (selectedTimeFilter != null) {
            val timeLabel = when (selectedTimeFilter) {
                "today" -> "Hari Ini"
                "week" -> "Seminggu Terakhir"
                "month" -> "Sebulan Terakhir"
                "custom" -> {
                    val start = startDate?.let { simpleDateFormat.format(it) } ?: "?"
                    val end = endDate?.let { simpleDateFormat.format(it) } ?: "?"
                    "$start - $end"
                }

                else -> selectedTimeFilter ?: ""
            }

            addChip(chipGroupTime, timeLabel, true) {
                selectedTimeFilter = null
                startDate = null
                endDate = null
                setupFilterChips()
                applyFilters()
            }
        }
        if (selectedCategories.isNotEmpty()) {
            selectedCategories.forEach { category ->
                addChip(chipGroupCategory, category, true) {
                    selectedCategories.remove(category)
                    setupFilterChips()
                    applyFilters()
                }
            }
        }
    }

    private fun addChip(
        chipGroup: ChipGroup,
        text: String,
        isCloseIconVisible: Boolean = false,
        onClick: (() -> Unit)? = null
    ) {
        val chip = Chip(requireContext()).apply {
            this.text = text
            this.isCloseIconVisible = isCloseIconVisible
            setEnsureMinTouchTargetSize(false)
            if (onClick != null) {
                setOnCloseIconClickListener { onClick() }
            }
        }
        chipGroup.addView(chip)
    }

    private fun getChangeTypeLabel(type: String): String {
        return when (type) {
            "CREATE" -> "Penambahan Baru"
            "UPDATE" -> "Pembaruan"
            else -> type
        }
    }

    @SuppressLint("SetTextI18n")
    private suspend fun loadUserHistory() {
        try {
            Log.d("DataFragment", "Loading all location history")
            withContext(Dispatchers.Main) {
                recyclerView.visibility = View.GONE
                emptyStateTextView.apply {
                    text = "Memuat riwayat perubahan..."
                    visibility = View.VISIBLE
                }
            }
            val historyList = locationRepository.getLocationHistory()
            Log.d("DataFragment", "History loaded: ${historyList.size} entries")
            originalHistoryList = historyList.sortedByDescending { it.changeDate }
            allCategories = originalHistoryList.map { it.currentVersion.category }.distinct()
            withContext(Dispatchers.Main) {
                if (historyList.isEmpty()) {
                    recyclerView.visibility = View.GONE
                    emptyStateTextView.apply {
                        text = "Belum ada data yang pernah Anda perbarui atau tambahkan"
                        visibility = View.VISIBLE
                    }
                } else {
                    applyFilters()
                }
            }

            withContext(Dispatchers.Main) {
                viewModel.fetchAllLocationHistory()
                    .observe(viewLifecycleOwner) { viewModelHistory ->
                        if (viewModelHistory.isNotEmpty() && historyList.isEmpty()) {
                            Log.d(
                                "DataFragment",
                                "Using history from ViewModel: ${viewModelHistory.size} entries"
                            )
                            originalHistoryList =
                                viewModelHistory.sortedByDescending { it.changeDate }
                            allCategories =
                                originalHistoryList.map { it.currentVersion.category }.distinct()
                            applyFilters()
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e("DataFragment", "Error loading history", e)
            withContext(Dispatchers.Main) {
                recyclerView.visibility = View.GONE
                emptyStateTextView.apply {
                    text = "Gagal memuat riwayat perubahan: ${e.message}"
                    visibility = View.VISIBLE
                }
            }
        }
    }

    @SuppressLint("InflateParams", "SetTextI18n")
    private fun showHistoryComparison(history: LocationHistory) {
        val fabFilter = requireActivity().findViewById<View>(R.id.fab_filter)
        fabFilter?.visibility = View.GONE
        val comparisonView = layoutInflater.inflate(R.layout.layout_vertical_comparison, null)
        val titleTextView = comparisonView.findViewById<TextView>(R.id.history_title)
        titleTextView.text = when (history.changeType) {
            "CREATE" -> "Detail Penambahan Data Baru"
            "UPDATE" -> "Perbandingan Data Sebelum dan Sesudah"
            else -> "Detail Perubahan Data"
        }
        val changeDateTextView = comparisonView.findViewById<TextView>(R.id.history_change_date)
        changeDateTextView.text =
            "Diubah pada: ${dateFormat.format(history.changeDate)} oleh ${history.changedBy}"
        val newDataContainer = comparisonView.findViewById<LinearLayout>(R.id.new_data_container)
        val oldDataContainer = comparisonView.findViewById<LinearLayout>(R.id.old_data_container)
        val oldDataHeader = comparisonView.findViewById<TextView>(R.id.old_data_header)
        newDataContainer.removeAllViews()
        oldDataContainer.removeAllViews()
        val changedFields = mutableMapOf<String, Boolean>()

        if (history.changeType == "UPDATE") {
            changedFields["placeName"] =
                history.previousVersion.placeName != history.currentVersion.placeName
            changedFields["placeAddress"] =
                history.previousVersion.placeAddress != history.currentVersion.placeAddress
            changedFields["category"] =
                history.previousVersion.category != history.currentVersion.category
            changedFields["description"] =
                history.previousVersion.description != history.currentVersion.description
            changedFields["placeTypes"] =
                history.previousVersion.placeTypes != history.currentVersion.placeTypes
            changedFields["status"] =
                history.previousVersion.status != history.currentVersion.status
            changedFields["placeBusinessStatus"] =
                history.previousVersion.placeBusinessStatus != history.currentVersion.placeBusinessStatus
            changedFields["source"] =
                history.previousVersion.source != history.currentVersion.source
            changedFields["updatedBy"] =
                history.previousVersion.updatedBy != history.currentVersion.updatedBy
        }
        addDataField(
            newDataContainer,
            "Nama Tempat",
            history.currentVersion.placeName ?: "",
            changedFields["placeName"] == true
        )
        addDataField(
            newDataContainer,
            "Alamat",
            history.currentVersion.placeAddress ?: "",
            changedFields["placeAddress"] == true
        )
        addDataField(
            newDataContainer,
            "Status",
            history.currentVersion.status ?: "",
            changedFields["status"] == true
        )
        addDataField(
            newDataContainer,
            "Status Bisnis",
            history.currentVersion.placeBusinessStatus ?: "",
            changedFields["placeBusinessStatus"] == true
        )
        addDataField(
            newDataContainer,
            "Kategori",
            history.currentVersion.category ?: "",
            changedFields["category"] == true
        )
        addDataField(
            newDataContainer,
            "Deskripsi",
            history.currentVersion.description ?: "",
            changedFields["description"] == true
        )
        addDataField(
            newDataContainer,
            "Tipe Tempat",
            history.currentVersion.placeTypes ?: "",
            changedFields["placeTypes"] == true
        )
        addDataField(
            newDataContainer,
            "Sumber",
            history.currentVersion.source ?: "",
            changedFields["source"] == true
        )
        addDataField(
            newDataContainer,
            "Diperbarui Oleh",
            history.currentVersion.updatedBy ?: "",
            changedFields["updatedBy"] == true
        )

        if (history.changeType == "UPDATE") {
            oldDataHeader.visibility = View.VISIBLE
            oldDataContainer.visibility = View.VISIBLE
            addDataField(
                oldDataContainer,
                "Nama Tempat",
                history.previousVersion.placeName ?: "",
                changedFields["placeName"] == true,
                true
            )
            addDataField(
                oldDataContainer,
                "Alamat",
                history.previousVersion.placeAddress ?: "",
                changedFields["placeAddress"] == true,
                true
            )
            addDataField(
                oldDataContainer,
                "Status",
                history.previousVersion.status ?: "",
                changedFields["status"] == true,
                true
            )
            addDataField(
                oldDataContainer,
                "Status Bisnis",
                history.previousVersion.placeBusinessStatus ?: "",
                changedFields["placeBusinessStatus"] == true,
                true
            )
            addDataField(
                oldDataContainer,
                "Kategori",
                history.previousVersion.category ?: "",
                changedFields["category"] == true,
                true
            )
            addDataField(
                oldDataContainer,
                "Deskripsi",
                history.previousVersion.description ?: "",
                changedFields["description"] == true,
                true
            )
            addDataField(
                oldDataContainer,
                "Tipe Tempat",
                history.previousVersion.placeTypes ?: "",
                changedFields["placeTypes"] == true,
                true
            )
            addDataField(
                oldDataContainer,
                "Sumber",
                history.previousVersion.source ?: "",
                changedFields["source"] == true,
                true
            )
            addDataField(
                oldDataContainer,
                "Diperbarui Oleh",
                history.previousVersion.updatedBy ?: "",
                changedFields["updatedBy"] == true,
                true
            )
        } else {
            oldDataHeader.visibility = View.GONE
            oldDataContainer.visibility = View.GONE
        }

        val closeButton = comparisonView.findViewById<Button>(R.id.close_comparison_button)
        closeButton.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            fabFilter?.visibility = View.VISIBLE
        }
        bottomSheetView.removeAllViews()
        bottomSheetView.addView(comparisonView)
        bottomSheetBehavior.addBottomSheetCallback(object :
            BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                    fabFilter?.visibility = View.VISIBLE
                    bottomSheetBehavior.removeBottomSheetCallback(this)
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {}
        })

        bottomSheetBehavior.apply {
            isFitToContents = true
            halfExpandedRatio = 0.6f
            state = BottomSheetBehavior.STATE_HALF_EXPANDED
            skipCollapsed = true
        }
    }


    private fun applyFilters() {
        lifecycleScope.launch(Dispatchers.Default) {
            var filteredList = originalHistoryList
            if (selectedTypes.isNotEmpty()) {
                filteredList = filteredList.filter { history ->
                    selectedTypes.contains(history.changeType)
                }
            }
            if (selectedTimeFilter != null) {
                val calendar = Calendar.getInstance()

                filteredList = when (selectedTimeFilter) {
                    "today" -> {
                        calendar.set(Calendar.HOUR_OF_DAY, 0)
                        calendar.set(Calendar.MINUTE, 0)
                        calendar.set(Calendar.SECOND, 0)
                        calendar.set(Calendar.MILLISECOND, 0)
                        val startOfDay = calendar.time

                        filteredList.filter { history ->
                            history.changeDate >= startOfDay
                        }
                    }

                    "week" -> {
                        calendar.add(Calendar.DAY_OF_YEAR, -7)
                        val weekAgo = calendar.time

                        filteredList.filter { history ->
                            history.changeDate >= weekAgo
                        }
                    }

                    "month" -> {
                        calendar.add(Calendar.MONTH, -1)
                        val monthAgo = calendar.time

                        filteredList.filter { history ->
                            history.changeDate >= monthAgo
                        }
                    }

                    "custom" -> {
                        filteredList.filter { history ->
                            val changeDate = history.changeDate
                            (startDate == null || changeDate >= startDate) &&
                                    (endDate == null || changeDate <= endDate)
                        }
                    }

                    else -> filteredList
                }
            }

            if (selectedCategories.isNotEmpty()) {
                filteredList = filteredList.filter { history ->
                    selectedCategories.contains(history.currentVersion.category)
                }
            }

            if (!searchQuery.isNullOrBlank()) {
                filteredList = filteredList.filter { history ->
                    history.currentVersion.placeName?.contains(
                        searchQuery!!,
                        ignoreCase = true
                    ) == true ||
                            history.locationId.contains(searchQuery!!, ignoreCase = true)
                }
            }

            withContext(Dispatchers.Main) {
                if (filteredList.isEmpty()) {
                    recyclerView.visibility = View.GONE
                    emptyStateTextView.apply {
                        text = "Tidak ada data yang sesuai dengan filter"
                        visibility = View.VISIBLE
                    }
                } else {
                    historyAdapter.submitList(filteredList)
                    recyclerView.visibility = View.VISIBLE
                    emptyStateTextView.visibility = View.GONE
                }
            }
        }
    }

    private fun showDatePicker(onDateSelected: (Date) -> Unit) {
        val calendar = Calendar.getInstance()

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                onDateSelected(calendar.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.show()
    }

    private fun showFilterDialog() {
        if (filterBottomSheet == null) {
            filterBottomSheet = BottomSheetDialog(requireContext())
            filterView = layoutInflater.inflate(R.layout.layout_filter_sheet, null)
            filterBottomSheet?.setContentView(filterView!!)
            setupFilterComponentsOnce(filterView!!)
        }

        updateFilterValues()

        filterBottomSheet?.show()
    }

    private fun updateFilterValues() {
        filterView?.let { view ->
            view.findViewById<TextInputEditText>(R.id.edit_search)?.setText(searchQuery ?: "")
            view.findViewById<ChipGroup>(R.id.chip_group_type)?.let { chipGroup ->
                val chipAll = chipGroup.findViewById<Chip>(R.id.chip_type_all)
                val chipCreate = chipGroup.findViewById<Chip>(R.id.chip_type_create)
                val chipUpdate = chipGroup.findViewById<Chip>(R.id.chip_type_update)
                chipAll?.isChecked = selectedTypes.isEmpty()
                chipCreate?.isChecked = selectedTypes.contains("CREATE")
                chipUpdate?.isChecked = selectedTypes.contains("UPDATE")
            }

            view.findViewById<ChipGroup>(R.id.chip_group_time)?.let { chipGroup ->
                val chipAll = chipGroup.findViewById<Chip>(R.id.chip_time_all)
                val chipToday = chipGroup.findViewById<Chip>(R.id.chip_time_today)
                val chipWeek = chipGroup.findViewById<Chip>(R.id.chip_time_week)
                val chipMonth = chipGroup.findViewById<Chip>(R.id.chip_time_month)
                val chipCustom = chipGroup.findViewById<Chip>(R.id.chip_time_custom)

                chipAll?.isChecked = selectedTimeFilter == null
                chipToday?.isChecked = selectedTimeFilter == "today"
                chipWeek?.isChecked = selectedTimeFilter == "week"
                chipMonth?.isChecked = selectedTimeFilter == "month"
                chipCustom?.isChecked = selectedTimeFilter == "custom"
            }

            val customDateContainer = view.findViewById<LinearLayout>(R.id.custom_date_container)
            customDateContainer?.visibility =
                if (selectedTimeFilter == "custom") View.VISIBLE else View.GONE

            view.findViewById<TextInputEditText>(R.id.edit_start_date)?.setText(
                startDate?.let { simpleDateFormat.format(it) } ?: ""
            )

            view.findViewById<TextInputEditText>(R.id.edit_end_date)?.setText(
                endDate?.let { simpleDateFormat.format(it) } ?: ""
            )

            view.findViewById<ChipGroup>(R.id.chip_group_category)?.let { chipGroup ->
                chipGroup.children.forEach { view ->
                    if (view is Chip) {
                        view.isChecked = selectedCategories.contains(view.text.toString())
                    }
                }
            }
        }
    }

    private fun setupFilterComponentsOnce(view: View) {
        val searchInput = view.findViewById<TextInputEditText>(R.id.edit_search)
        var searchJob: Job? = null
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchQuery = s?.toString()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) =
                Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        })
        setupTypeChips(view)
        setupTimeChips(view)

        lifecycleScope.launch(Dispatchers.Default) {
            withContext(Dispatchers.Main) {
                setupCategoryChips(view, allCategories)
            }
        }

        view.findViewById<MaterialButton>(R.id.btn_apply_filter).setOnClickListener {
            applyFilters()
            filterBottomSheet?.dismiss()
        }

        view.findViewById<MaterialButton>(R.id.btn_reset_filter).setOnClickListener {
            searchQuery = null
            selectedTypes.clear()
            selectedTimeFilter = null
            startDate = null
            endDate = null
            selectedCategories.clear()
            setupFilterChips()
            updateFilterValues()
            applyFilters()
            filterBottomSheet?.dismiss()
        }
    }

    private fun setupTypeChips(view: View) {
        val chipGroup = view.findViewById<ChipGroup>(R.id.chip_group_type)
        val radioGroup = view.findViewById<RadioGroup>(R.id.radio_group_type)
        chipGroup.removeAllViews()
        radioGroup.removeAllViews()

        val chipAll = createFilterChip(requireContext(), "Semua").apply {
            id = R.id.chip_type_all
            isChecked = selectedTypes.isEmpty()
        }
        chipGroup.addView(chipAll)

        val chipCreate = createFilterChip(requireContext(), "Penambahan Baru").apply {
            id = R.id.chip_type_create
            isChecked = selectedTypes.contains("CREATE")
        }
        chipGroup.addView(chipCreate)

        val chipUpdate = createFilterChip(requireContext(), "Pembaruan").apply {
            id = R.id.chip_type_update
            isChecked = selectedTypes.contains("UPDATE")
        }
        chipGroup.addView(chipUpdate)

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            selectedTypes.clear()
            if (checkedIds.contains(chipCreate.id)) {
                selectedTypes.add("CREATE")
            }
            if (checkedIds.contains(chipUpdate.id)) {
                selectedTypes.add("UPDATE")
            }
        }
    }

    private fun createFilterChip(context: Context, text: String): Chip {
        return Chip(context).apply {
            id = View.generateViewId()
            this.text = text
            isCheckable = true
            chipStrokeWidth = 1f
            setChipStrokeColorResource(com.google.android.material.R.color.material_on_surface_stroke)
            setEnsureMinTouchTargetSize(false)
            setTextAppearanceResource(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
            setChipBackgroundColorResource(com.google.android.material.R.color.m3_chip_background_color)
        }
    }

    private fun setupTimeChips(view: View) {
        val chipGroup = view.findViewById<ChipGroup>(R.id.chip_group_time)
        val radioGroup = view.findViewById<RadioGroup>(R.id.radio_group_time)
        chipGroup.removeAllViews()
        radioGroup.removeAllViews()

        val chipAll = createFilterChip(requireContext(), "Semua Waktu").apply {
            id = R.id.chip_time_all
            isChecked = selectedTimeFilter == null
        }
        chipGroup.addView(chipAll)

        val chipToday = createFilterChip(requireContext(), "Hari Ini").apply {
            id = R.id.chip_time_today
            isChecked = selectedTimeFilter == "today"
        }
        chipGroup.addView(chipToday)

        val chipWeek = createFilterChip(requireContext(), "Seminggu Terakhir").apply {
            id = R.id.chip_time_week
            isChecked = selectedTimeFilter == "week"
        }
        chipGroup.addView(chipWeek)

        val chipMonth = createFilterChip(requireContext(), "Sebulan Terakhir").apply {
            id = R.id.chip_time_month
            isChecked = selectedTimeFilter == "month"
        }
        chipGroup.addView(chipMonth)

        val chipCustom = createFilterChip(requireContext(), "Rentang Waktu Kustom").apply {
            id = R.id.chip_time_custom
            isChecked = selectedTimeFilter == "custom"
        }
        chipGroup.addView(chipCustom)

        val customDateContainer = view.findViewById<LinearLayout>(R.id.custom_date_container)
        customDateContainer.visibility =
            if (selectedTimeFilter == "custom") View.VISIBLE else View.GONE
        val startDateLayout = view.findViewById<TextInputLayout>(R.id.start_date_layout)
        val endDateLayout = view.findViewById<TextInputLayout>(R.id.end_date_layout)
        val startDateInput = view.findViewById<TextInputEditText>(R.id.edit_start_date)
        startDateInput.setText(startDate?.let { simpleDateFormat.format(it) } ?: "")
        val endDateInput = view.findViewById<TextInputEditText>(R.id.edit_end_date)
        endDateInput.setText(endDate?.let { simpleDateFormat.format(it) } ?: "")
        val dateClickListener = View.OnClickListener {
            when (it.id) {
                R.id.edit_start_date -> {
                    showDatePicker { selectedDate ->
                        startDate = selectedDate
                        startDateInput.setText(simpleDateFormat.format(selectedDate))
                    }
                }

                R.id.edit_end_date -> {
                    showDatePicker { selectedDate ->
                        endDate = selectedDate
                        endDateInput.setText(simpleDateFormat.format(selectedDate))
                    }
                }
            }
        }

        startDateInput.setOnClickListener(dateClickListener)
        endDateInput.setOnClickListener(dateClickListener)

        startDateLayout.setEndIconOnClickListener {
            showDatePicker { selectedDate ->
                startDate = selectedDate
                startDateInput.setText(simpleDateFormat.format(selectedDate))
            }
        }

        endDateLayout.setEndIconOnClickListener {
            showDatePicker { selectedDate ->
                endDate = selectedDate
                endDateInput.setText(simpleDateFormat.format(selectedDate))
            }
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            selectedTimeFilter = when {
                checkedIds.contains(chipToday.id) -> "today"
                checkedIds.contains(chipWeek.id) -> "week"
                checkedIds.contains(chipMonth.id) -> "month"
                checkedIds.contains(chipCustom.id) -> "custom"
                else -> null
            }

            customDateContainer.visibility =
                if (selectedTimeFilter == "custom") View.VISIBLE else View.GONE
        }
    }

    private fun setupCategoryChips(view: View, categories: List<String>) {
        val chipGroup = view.findViewById<ChipGroup>(R.id.chip_group_category)
        chipGroup.removeAllViews()
        categories.forEach { category ->
            val chip = Chip(requireContext()).apply {
                id = View.generateViewId()
                text = category
                isCheckable = true
                isChecked = selectedCategories.contains(category)
                chipStrokeWidth = 1f
                setChipStrokeColorResource(com.google.android.material.R.color.material_on_surface_stroke)
                setEnsureMinTouchTargetSize(false)

                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        if (!selectedCategories.contains(category)) {
                            selectedCategories.add(category)
                        }
                    } else {
                        selectedCategories.remove(category)
                    }
                }
            }
            chipGroup.addView(chip)
        }

        val categoryContainer = view.findViewById<LinearLayout>(R.id.category_container)
        categoryContainer.visibility = View.GONE
        categoryContainer.removeAllViews()
    }

    private fun addDataField(
        container: LinearLayout,
        label: String,
        value: String,
        isChanged: Boolean,
        isOldData: Boolean = false
    ) {
        val context = requireContext()
        val typedValue = TypedValue()
        context.theme.resolveAttribute(
            com.google.android.material.R.attr.colorOnSurface,
            typedValue,
            true
        )
        val colorOnSurface = ContextCompat.getColor(context, typedValue.resourceId)
        val fieldLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(16, 12, 16, 16)
            background = resources.getDrawable(R.drawable.bottom_border, null)
        }

        val labelTextView = TextView(context).apply {
            text = label
            textSize = 14f
            setTextColor(colorOnSurface)
        }
        fieldLayout.addView(labelTextView)

        val valueTextView = TextView(context).apply {
            text = if (value.isEmpty()) "-" else value
            textSize = 16f
            setTextColor(
                when {
                    isChanged && isOldData -> ContextCompat.getColor(
                        context,
                        android.R.color.holo_red_dark
                    )

                    isChanged -> ContextCompat.getColor(context, android.R.color.holo_green_dark)
                    else -> colorOnSurface
                }
            )

        }
        fieldLayout.addView(valueTextView)
        container.addView(fieldLayout)
    }
}