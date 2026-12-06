package org.setu.returnpoint

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class AddEditActivity : AppCompatActivity() {

    private lateinit var nameInput: TextInputEditText
    private lateinit var addressInput: TextInputEditText
    private lateinit var townInput: TextInputEditText
    private lateinit var countyInput: AutoCompleteTextView
    private lateinit var methodInput: AutoCompleteTextView
    private lateinit var notesInput: TextInputEditText
    private lateinit var lastVisitedInput: TextInputEditText
    private lateinit var latitudeInput: TextInputEditText
    private lateinit var longitudeInput: TextInputEditText

    private lateinit var nameLayout: TextInputLayout
    private lateinit var addressLayout: TextInputLayout
    private lateinit var townLayout: TextInputLayout
    private lateinit var countyLayout: TextInputLayout
    private lateinit var latitudeLayout: TextInputLayout
    private lateinit var longitudeLayout: TextInputLayout

    private lateinit var imagePreview: ImageView
    private var selectedImageUri: Uri? = null
    private var selectedDate: Long? = null

    private var original: ReturnPoint? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_edit)

        setSupportActionBar(findViewById<MaterialToolbar>(R.id.toolbar))

        nameInput = findViewById(R.id.nameInput)
        addressInput = findViewById(R.id.addressInput)
        townInput = findViewById(R.id.townInput)
        countyInput = findViewById(R.id.countyInput)
        methodInput = findViewById(R.id.methodInput)
        notesInput = findViewById(R.id.notesInput)
        lastVisitedInput = findViewById(R.id.lastVisitedInput)
        latitudeInput = findViewById(R.id.latitudeInput)
        longitudeInput = findViewById(R.id.longitudeInput)

        nameLayout = findViewById(R.id.nameLayout)
        addressLayout = findViewById(R.id.addressLayout)
        townLayout = findViewById(R.id.townLayout)
        countyLayout = findViewById(R.id.countyLayout)
        latitudeLayout = findViewById(R.id.latitudeLayout)
        longitudeLayout = findViewById(R.id.longitudeLayout)

        imagePreview = findViewById(R.id.imageViewAdd)

        val imagePicker =
            registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                if (uri != null) {
                    // Keep access to the photo after the app restarts, when the provider allows it.
                    try {
                        contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: SecurityException) {
                        // Some providers do not grant persistable access.
                    }

                    selectedImageUri = uri
                    imagePreview.setImageURI(uri)
                }
            }

        findViewById<Button>(R.id.imagePickButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        val mapPicker =
            registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data ?: return@registerForActivityResult
                    val latitude = data.getDoubleExtra("latitude", 0.0)
                    val longitude = data.getDoubleExtra("longitude", 0.0)

                    latitudeInput.setText(latitude.toString())
                    longitudeInput.setText(longitude.toString())
                }
            }

        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)

            // Start the map at the location already in the form, if there is one.
            val latitude = latitudeInput.text.toString().toDoubleOrNull()
            val longitude = longitudeInput.text.toString().toDoubleOrNull()
            if (latitude != null && longitude != null) {
                intent.putExtra("latitude", latitude)
                intent.putExtra("longitude", longitude)
            }
            intent.putExtra("title", nameInput.text.toString().trim())
            intent.putExtra("id", original?.id ?: -1L)

            mapPicker.launch(intent)
        }

        countyInput.setAdapter(
            ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                irishCounties
            )
        )

        methodInput.setAdapter(
            ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                ReturnMethod.values().map { it.label }
            )
        )
        methodInput.setText(ReturnMethod.UNKNOWN.label, false)

        lastVisitedInput.setOnClickListener {
            showDatePicker()
        }

        val saveButton = findViewById<Button>(R.id.saveButton)
        val cancelButton = findViewById<Button>(R.id.cancelButton)

        val id = intent.getLongExtra("id", -1L)

        if (id != -1L) {
            setTitle(R.string.edit_point)

            loadExistingPoint(id)
        }

        // After a rotation, put back the photo and date chosen before it.
        if (savedInstanceState != null) {
            selectedImageUri = savedInstanceState.getString("imageUri")?.let { Uri.parse(it) }
            selectedImageUri?.let { imagePreview.setImageURI(it) }

            if (savedInstanceState.containsKey("lastVisited")) {
                selectedDate = savedInstanceState.getLong("lastVisited")
            }
        }

        saveButton.setOnClickListener {
            savePoint()
        }

        cancelButton.setOnClickListener {
            finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        // The text fields save themselves, but these two values only live in
        // variables, so they would be lost when the activity is recreated.
        outState.putString("imageUri", selectedImageUri?.toString())
        selectedDate?.let { outState.putLong("lastVisited", it) }
    }

    private fun showDatePicker() {
        // Only allow today or earlier, as a visit cannot be in the future.
        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointBackward.now())
            .build()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.pick_date_title)
            .setSelection(selectedDate ?: MaterialDatePicker.todayInUtcMilliseconds())
            .setCalendarConstraints(constraints)
            .build()

        picker.addOnPositiveButtonClickListener { millis ->
            selectedDate = millis
            lastVisitedInput.setText(formatDate(millis))
        }

        picker.show(supportFragmentManager, "lastVisitedPicker")
    }

    private fun loadExistingPoint(id: Long) {

        val point = AppData.returnPoints.findOne(id)

        if (point == null) {
            Toast.makeText(
                this,
                R.string.point_not_found,
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        original = point

        nameInput.setText(point.name)
        addressInput.setText(point.address)
        townInput.setText(point.town)
        countyInput.setText(point.county, false)
        methodInput.setText(point.returnMethod.label, false)
        notesInput.setText(point.notes)

        point.latitude?.let { latitudeInput.setText(it.toString()) }
        point.longitude?.let { longitudeInput.setText(it.toString()) }

        selectedDate = point.lastVisited
        selectedDate?.let { lastVisitedInput.setText(formatDate(it)) }

        selectedImageUri = point.imageUri?.let { Uri.parse(it) }

        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun savePoint() {

        val method = ReturnMethod.values()
            .find { it.label == methodInput.text.toString() }
            ?: ReturnMethod.UNKNOWN

        // Blank means no location; text that is not a number becomes null here
        // and is reported below.
        val latitudeText = latitudeInput.text.toString().trim()
        val longitudeText = longitudeInput.text.toString().trim()
        val latitude = latitudeText.toDoubleOrNull()
        val longitude = longitudeText.toDoubleOrNull()

        val draft = (original ?: ReturnPoint()).copy(
            name = nameInput.text.toString().trim(),
            address = addressInput.text.toString().trim(),
            town = townInput.text.toString().trim(),
            county = countyInput.text.toString(),
            returnMethod = method,
            notes = notesInput.text.toString().trim(),
            imageUri = selectedImageUri?.toString(),
            lastVisited = selectedDate,
            latitude = latitude,
            longitude = longitude
        )

        val errors = validate(draft).toMutableMap()

        if (latitudeText.isNotEmpty() && latitude == null) {
            errors["latitude"] = getString(R.string.error_not_a_number)
        }
        if (longitudeText.isNotEmpty() && longitude == null) {
            errors["longitude"] = getString(R.string.error_not_a_number)
        }

        nameLayout.error = errors["name"]
        addressLayout.error = errors["address"]
        townLayout.error = errors["town"]
        countyLayout.error = errors["county"]
        latitudeLayout.error = errors["latitude"]
        longitudeLayout.error = errors["longitude"]

        if (errors.isNotEmpty()) {
            return
        }

        if (original == null) {
            AppData.returnPoints.create(draft)
        } else {
            AppData.returnPoints.update(draft)
        }

        Toast.makeText(
            this,
            R.string.point_saved,
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
