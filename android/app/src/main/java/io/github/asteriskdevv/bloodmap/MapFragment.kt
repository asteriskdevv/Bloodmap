package io.github.asteriskdevv.bloodmap

import android.Manifest
import android.R.drawable
import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.OnMapLongClickListener
import com.google.android.gms.maps.GoogleMap.OnMarkerClickListener
import com.google.android.gms.maps.GoogleMap.OnMyLocationButtonClickListener
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.material.snackbar.Snackbar
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class MapFragment : Fragment(), OnMapReadyCallback {
    private var title: String? = null
    private var content: String? = null
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var isLocationBtnPressed = false
    private var task: String? = null
    private var reportContent: String? = null
    private var role: String? = null
    private var id: String? = null
    private var mId = 0
    private var mMap: GoogleMap? = null
    private val handler = Handler(Looper.getMainLooper())
    private val client = OkHttpClient()


//    interface LocationCallback {
//        fun onLocationReceived(location: LatLng?)
//    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
////        if (getArguments() != null) {
////            role = getArguments()!!.getString("role")
////            id = getArguments()!!.getString("id")
////            fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
////            Toast.makeText(requireActivity(), role, Toast.LENGTH_SHORT).show()
////        }
////        if (role == "user") {
////            this.announcement
////        }
//    }
//
//    val allMarkers: Unit
//        get() {
//            val url = "Http://10.0.2.2:3000/allmarkers"
//            val request = Request.Builder().url(url).build()
//
//            client.newCall(request).enqueue(object : Callback {
//                override fun onFailure(call: Call?, e: IOException?) {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "An error occurred while loading the markers",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//
//                @Throws(IOException::class)
//                override fun onResponse(call: Call?, response: Response) {
//                    if (response.isSuccessful) {
//                        val responseData = response.body!!.string()
//                        try {
//                            val markers = JSONArray(responseData)
//                            handler.post(Runnable {
//                                for (i in 0..<markers.length()) {
//                                    try {
//                                        val marker = markers.getJSONObject(i)
//                                        val name = marker.getString("name")
//                                        val latitude = marker.getDouble("latitude")
//                                        val longitude = marker.getDouble("longitude")
//                                        val description =
//                                            marker.getString("description")
//                                        val markerLocation = LatLng(latitude, longitude)
//
//                                        mMap!!.addMarker(
//                                            MarkerOptions().position(markerLocation).title(name)
//                                                .snippet(description)
//                                        )
//                                    } catch (e: JSONException) {
//                                        e.printStackTrace()
//                                    }
//                                }
//                            })
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    } else {
//                        handler.post(Runnable {
//                            Toast.makeText(
//                                requireActivity(),
//                                "An error occurred while loading the markers",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        })
//                    }
//                }
//            })
//        }
//
//    fun getMarker(markerName: String, marker: Marker) {
//        val url = "Http://10.0.2.2:3000/marker/" + markerName
//        val request = Request.Builder().url(url).build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call?, e: IOException?) {
//                handler.post(Runnable {
//                    Toast.makeText(
//                        requireActivity(),
//                        "An error occurred while loading the information",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            override fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    try {
//                        val responseData = response.body!!.string()
//                        val jsonObject = JSONObject(responseData)
//                        val title = jsonObject.getString("name")
//                        var description = jsonObject.optString("description")
//                        if (description == "null") {
//                            description = "No description is provided."
//                        }
//                        val descriptionFinal = description
//                        mId = jsonObject.getInt("id")
//
//                        handler.post(Runnable {
//                            marker.setTitle(title)
//                            marker.setSnippet(descriptionFinal)
//                            showOptions(marker)
//                        })
//                    } catch (e: JSONException) {
//                        e.printStackTrace()
//                    }
//                } else {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "An error occurred while loading the marker",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//            }
//        })
//    }
//
//    fun requestPermission() {
//        ActivityCompat.requestPermissions(
//            requireActivity(),
//            arrayOf<String>(
//                Manifest.permission.WRITE_EXTERNAL_STORAGE,
//                Manifest.permission.ACCESS_FINE_LOCATION,
//                Manifest.permission.ACCESS_COARSE_LOCATION,
//                Manifest.permission.POST_NOTIFICATIONS
//            ),
//            1
//        )
//    }
//
//    override fun onRequestPermissionsResult(
//        requestCode: Int,
//        permissions: Array<String?>,
//        grantResults: IntArray
//    ) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        if (requestCode == 1) {
//            var allGranted = true
//            for (i in grantResults.indices) {
//                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
//                    allGranted = false
//                    break
//                }
//            }
//            if (allGranted) {
//                if (task == "generateReport") {
//                    exportFile(reportContent!!)
//                } else if (task == "acquireLists") {
//                    exportFile(reportContent!!)
//                } else if (task == "getMyLocation") {
//                    if (ActivityCompat.checkSelfPermission(
//                            requireActivity(),
//                            Manifest.permission.ACCESS_FINE_LOCATION
//                        ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
//                            requireActivity(),
//                            Manifest.permission.ACCESS_COARSE_LOCATION
//                        ) != PackageManager.PERMISSION_GRANTED
//                    ) {
//                        return
//                    }
//                    mMap!!.setMyLocationEnabled(true)
//                } else if (task == "showNotification") {
//                    showNotification(this.title, this.content)
//                }
//            }
//        }
//    }
//
//    fun createMarker(latLng: LatLng) {
//        val builder = AlertDialog.Builder(requireActivity())
//        builder.setTitle("Marker generate form")
//
//        val popupView = getLayoutInflater().inflate(R.layout.layout_popup, null)
//        val nameField = popupView.findViewById<EditText>(R.id.name)
//        val descriptionField = popupView.findViewById<EditText>(R.id.blood_type)
//
//        descriptionField.setHint("description")
//        builder.setView(popupView)
//        builder.setPositiveButton(
//            "Create",
//            DialogInterface.OnClickListener { dialog: DialogInterface?, which: Int ->
//                val markerName = nameField.getText().toString()
//                val description = descriptionField.getText().toString()
//                if (markerName.isEmpty() || description.isEmpty()) {
//                    Toast.makeText(
//                        requireActivity(),
//                        "Either name or description is empty.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                } else {
//                    val markerOptions =
//                        MarkerOptions().position(latLng).title(markerName).snippet(description)
//                    mMap!!.addMarker(markerOptions)
//                    setMarker(markerName, description, latLng)
//                }
//            })
//        builder.setNegativeButton(
//            "Cancel",
//            DialogInterface.OnClickListener { dialog: DialogInterface?, which: Int ->
//                dialog!!.dismiss()
//            })
//        val dialog = builder.create()
//        dialog.show()
//    }
//
//    fun setMarker(markerName: String?, description: String?, latLng: LatLng) {
//        val url = "http://10.0.2.2:3000/setMarker"
//        val latitude = latLng.latitude
//        val longitude = latLng.longitude
//        val client = OkHttpClient()
//        val jsonObject = JSONObject()
//
//        try {
//            jsonObject.put("name", markerName)
//            jsonObject.put("description", description)
//            jsonObject.put("latitude", latitude)
//            jsonObject.put("longitude", longitude)
//        } catch (e: JSONException) {
//            e.printStackTrace()
//            Toast.makeText(
//                requireActivity(),
//                "An error occurred while adding the marker.",
//                Toast.LENGTH_SHORT
//            ).show()
//            return
//        }
//
//        val requestBody: RequestBody =
//            RequestBody.create(jsonObject.toString(), parse.parse("application/json"))
//        val request = Request.Builder().url(url).post(requestBody).build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call?, e: IOException?) {
//                handler.post(Runnable {
//                    Toast.makeText(
//                        requireActivity(),
//                        "An error occurred while adding the marker",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            override fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "Marker added successfully.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                } else {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "An error occurred while adding the marker",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//                response.body!!.close()
//            }
//        })
//    }
//
//    override fun onCreateView(
//        inflater: LayoutInflater,
//        container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View? {
//        val rootView = inflater.inflate(R.layout.fragment_map, container, false)
//        val mapFragment =
//            getChildFragmentManager().findFragmentById(R.id.map) as SupportMapFragment?
//        if (mapFragment != null) {
//            mapFragment.getMapAsync(this)
//        }
//        return rootView
//    }
//
//    fun showPopup() {
//        val builder = AlertDialog.Builder(requireActivity())
//        builder.setTitle("Registration form")
//
//        val popupView = getLayoutInflater().inflate(R.layout.layout_popup, null)
//        val nameField = popupView.findViewById<EditText>(R.id.name)
//        val bloodTypeField = popupView.findViewById<EditText>(R.id.blood_type)
//
//        builder.setView(popupView)
//        builder.setPositiveButton(
//            "Submit",
//            DialogInterface.OnClickListener { dialog: DialogInterface?, which: Int ->
//                val name = nameField.getText().toString()
//                val bloodType = bloodTypeField.getText().toString()
//                if (name.isEmpty() || bloodType.isEmpty()) {
//                    Toast.makeText(
//                        requireActivity(),
//                        "Either name or blood type is empty.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                } else {
//                    submit(name, bloodType)
//                }
//            })
//        builder.setNegativeButton(
//            "Cancel",
//            DialogInterface.OnClickListener { dialog: DialogInterface?, which: Int ->
//                dialog!!.dismiss()
//            })
//
//        val dialog = builder.create()
//        dialog.show()
//    }
//
//    fun submit(name: String?, bloodType: String?) {
//        val url = "http://10.0.2.2:3000/donation"
//        val userId: String? = id
//        val markerId = mId
//
//        val client = OkHttpClient()
//        val jsonObject = JSONObject()
//        try {
//            jsonObject.put("user_id", userId)
//            jsonObject.put("marker_id", markerId)
//            jsonObject.put("name", name)
//            jsonObject.put("blood_type", bloodType)
//        } catch (e: JSONException) {
//            e.printStackTrace()
//            return
//        }
//
//        val requestBody = RequestBody.create(parse.parse("application/json"), jsonObject.toString())
//        val request = Request.Builder().url(url).post(requestBody).build()
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call?, e: IOException) {
//                e.printStackTrace()
//                handler.post(Runnable {
//                    Toast.makeText(
//                        requireActivity(),
//                        "A network error occurred." + e.message,
//                        Toast.LENGTH_SHORT
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            override fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "Donation registration submitted.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                } else {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "An Error occurred. " + response.code + response.message,
//                            Toast.LENGTH_LONG
//                        ).show()
//                    })
//                }
//            }
//        })
//    }
//
//    fun generateReport() {
//        val url = "http://10.0.2.2:3000/report/" + mId
//        val client = OkHttpClient()
//        val request = Request.Builder().url(url).build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call?, e: IOException?) {
//                handler.post(Runnable {
//                    Toast.makeText(
//                        requireActivity(),
//                        "An error occurred while generating the report.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            override fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    try {
//                        val responseData = response.body!!.string()
//                        val bloodTypesArray = JSONArray(responseData)
//
//                        val bloodTypeDetails = StringBuilder()
//                        var totalBloodVolume = 0.0
//                        var totalDonors = 0
//
//                        for (i in 0..<bloodTypesArray.length()) {
//                            val bloodType = bloodTypesArray.getJSONObject(i)
//
//                            val bloodTypeName = bloodType.getString("bloodType")
//                            val bloodTypeCount = bloodType.getInt("totalDonors")
//                            val bloodVolume = bloodType.getDouble("totalBloodVolume")
//
//                            totalDonors = totalDonors + bloodTypeCount
//                            totalBloodVolume = totalBloodVolume + bloodVolume
//
//                            bloodTypeDetails.append(bloodTypeName).append(": ")
//                                .append(bloodTypeCount).append(" donors, ").append(bloodVolume)
//                                .append(" L\n")
//                        }
//
//                        val report = "Bloodbank ID: " + mId + "\n" +
//                                "Total Donors: " + totalDonors + "\n" +
//                                "Total Blood Volume: " + totalBloodVolume + " L\n" +
//                                "Blood Types:\n" + bloodTypeDetails.toString()
//                        task = "generateReport"
//                        versionCheck(report)
//                    } catch (e: JSONException) {
//                        e.printStackTrace()
//                        handler.post(Runnable {
//                            Toast.makeText(
//                                requireActivity(),
//                                "An error occurred while parsing the report.",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        })
//                    }
//                } else {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "An error occurred while loading the report.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//            }
//        })
//    }
//
//    fun versionCheck(report: String) {
//        if (Build.VERSION.SDK_INT <= 28) {
//            if (hasWritePermission()) {
//                exportFile(report)
//            } else {
//                reportContent = report
//                requestPermission()
//            }
//        } else {
//            exportViaMediaStore(report)
//        }
//    }
//
//    fun hasWritePermission(): Boolean {
//        return ActivityCompat.checkSelfPermission(
//            requireActivity(),
//            Manifest.permission.WRITE_EXTERNAL_STORAGE
//        ) == PackageManager.PERMISSION_GRANTED
//    }
//
//    fun exportViaMediaStore(report: String) {
//        var filename = ""
//        if (task == "generateReport") {
//            filename = "donation_report.txt"
//        } else if (task == "acquireLists") {
//            filename = "donation_list.txt"
//        }
//        val contentValues = ContentValues()
//        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
//        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
//        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//            val uri = requireActivity().getContentResolver()
//                .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
//            if (uri != null) {
//                try {
//                    val outputStream = requireActivity().getContentResolver().openOutputStream(uri)
//                    if (outputStream != null) {
//                        outputStream.write(report.toByteArray())
//                        outputStream.close()
//                        handler.post(Runnable {
//                            Snackbar.make(
//                                requireView(),
//                                "Report successfully generated. The report can be found in the downloads directory.",
//                                Snackbar.LENGTH_LONG
//                            ).show()
//                        })
//                    }
//                } catch (e: IOException) {
//                    e.printStackTrace()
//                    handler.post(Runnable {
//                        Snackbar.make(
//                            requireView(),
//                            "An error occurred while saving the report.",
//                            Snackbar.LENGTH_LONG
//                        ).show()
//                    })
//                }
//            }
//        }
//    }
//
//    fun exportFile(report: String) {
//        var filename = ""
//        if (task == "generateReport") {
//            filename = "donation_report.txt"
//        } else if (task == "acquireLists") {
//            filename = "donation_list.txt"
//        }
//        val directory =
//            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
//        val file = File(directory, filename)
//
//        try {
//            val fileOutputStream = FileOutputStream(file)
//            fileOutputStream.write(report.toByteArray())
//            handler.post(Runnable {
//                Toast.makeText(
//                    requireActivity(),
//                    "Report/list successfully generated. The report can be found in the downloads directory.",
//                    Toast.LENGTH_LONG
//                ).show()
//            })
//        } catch (e: IOException) {
//            e.printStackTrace()
//            handler.post(Runnable {
//                Toast.makeText(
//                    requireActivity(),
//                    "An error occurred while saving the report/list.",
//                    Toast.LENGTH_SHORT
//                ).show()
//            })
//        }
//    }
//
//    fun acquireLists() {
//        val url = "http://10.0.2.2:3000/download/" + mId
//        val client = OkHttpClient()
//        val request = Request.Builder().url(url).build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call?, e: IOException) {
//                e.printStackTrace()
//                handler.post(Runnable {
//                    Toast.makeText(
//                        requireActivity(),
//                        "An error occurred while getting lists",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            override fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    try {
//                        val responseData = response.body!!.string()
//                        val jsonArray = JSONArray(responseData)
//
//                        val builder = StringBuilder()
//                        builder.append("Donation list\n")
//                        builder.append("-------------------\n")
//                        for (i in 0..<jsonArray.length()) {
//                            val user = jsonArray.getJSONObject(i)
//                            val userId = user.getString("userId")
//                            val userName = user.getString("userName")
//                            val bloodType = user.getString("bloodType")
//
//                            builder.append("user Id: ").append(userId).append("\n")
//                            builder.append("Name: ").append(userName).append("\n")
//                            builder.append("Blood Type: ").append(bloodType).append("\n")
//                            builder.append("-------------------\n")
//                        }
//                        val report = builder.toString()
//                        task = "acquireLists"
//                        versionCheck(report)
//                    } catch (e: JSONException) {
//                        e.printStackTrace()
//                        handler.post(Runnable {
//                            Toast.makeText(
//                                requireActivity(),
//                                "An error occurred while parsing the list.",
//                                Toast.LENGTH_LONG
//                            ).show()
//                        })
//                    }
//                } else {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "An error occurred while acquiring the result.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//            }
//        })
//    }
//
//    fun showVolunteerForm() {
//        val builder = AlertDialog.Builder(requireActivity())
//        builder.setTitle("Volunteer registration form")
//
//        val popupView = getLayoutInflater().inflate(R.layout.layout_popup, null)
//        val nameField = popupView.findViewById<EditText>(R.id.name)
//        val dateField = popupView.findViewById<EditText>(R.id.blood_type)
//
//        dateField.setHint("date ex/20241221")
//        builder.setView(popupView)
//        builder.setPositiveButton(
//            "Submit",
//            DialogInterface.OnClickListener { dialog: DialogInterface?, which: Int ->
//                val name = nameField.getText().toString()
//                val date = dateField.getText().toString()
//                if (name.isEmpty() || date.isEmpty()) {
//                    Toast.makeText(
//                        requireActivity(),
//                        "Either name or date is empty.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                } else {
//                    registerVolunteer(name, date)
//                }
//            })
//        builder.setNegativeButton(
//            "Cancel",
//            DialogInterface.OnClickListener { dialog: DialogInterface?, which: Int ->
//                dialog!!.dismiss()
//            })
//        val dialog = builder.create()
//        dialog.show()
//    }
//
//    fun registerVolunteer(name: String?, date: String?) {
//        val url = "http://10.0.2.2:3000/volunteer/" + mId
//        val client = OkHttpClient()
//        val jsonObject = JSONObject()
//        try {
//            jsonObject.put("name", name)
//            jsonObject.put("date", date)
//        } catch (e: JSONException) {
//            e.printStackTrace()
//        }
//
//        val requestBody: RequestBody =
//            RequestBody.create(jsonObject.toString(), parse.parse("application/json"))
//        val request = Request.Builder().url(url).post(requestBody).build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call?, e: IOException?) {
//                handler.post(Runnable {
//                    Toast.makeText(
//                        requireActivity(),
//                        "An error occurred while requesting to the server.",
//                        Toast.LENGTH_LONG
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            override fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "Volunteer registration succeed.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                } else {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "An error occurred while registering as volunteer.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//                response.body!!.close()
//            }
//        })
//    }

//    fun setAnnouncement() {
//        val builder = AlertDialog.Builder(requireActivity())
//        builder.setTitle("Set announcement")
//
//        val popupView = getLayoutInflater().inflate(R.layout.layout_popup, null)
//        val titleField = popupView.findViewById<EditText>(R.id.name)
//        val contentField = popupView.findViewById<EditText>(R.id.blood_type)
//
//        titleField.setHint("title")
//        contentField.setHint("announcement content")
//        builder.setView(popupView)
//        builder.setPositiveButton(
//            "Send",
//            DialogInterface.OnClickListener { dialog: DialogInterface?, which: Int ->
//                val title = titleField.getText().toString()
//                val content = contentField.getText().toString()
//                if (title.isEmpty() || content.isEmpty()) {
//                    Toast.makeText(
//                        requireActivity(),
//                        "Either title or content is empty.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                } else {
//                    sendAnnouncement(title, content)
//                }
//            })
//        builder.setNegativeButton(
//            "Cancel",
//            DialogInterface.OnClickListener { dialog: DialogInterface?, which: Int ->
//                dialog!!.dismiss()
//            })
//        val dialog = builder.create()
//        dialog.show()
//    }

//    fun sendAnnouncement(title: String?, content: String?) {
//        val url = "http://10.0.2.2:3000/setAnnouncement"
//        val client = OkHttpClient()
//        val jsonObject = JSONObject()
//
//        try {
//            jsonObject.put("title", title)
//            jsonObject.put("content", content)
//        } catch (e: JSONException) {
//            e.printStackTrace()
//            Log.d("JSON Error", "JSON error occurred")
//            return
//        }
//
//        val requestBody: RequestBody =
//            RequestBody.create(jsonObject.toString(), get.get("application/json"))
//        val request = Request.Builder().url(url).post(requestBody).build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call?, e: IOException?) {
//                handler.post(Runnable {
//                    Toast.makeText(
//                        requireActivity(),
//                        "An error occurred while setting an announcement.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            override fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "Announcement set successfully.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                } else {
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "An error occurred while setting an announcement.",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//            }
//        })
//    }

//    val announcement: Unit
//        get() {
//            val url = "http://10.0.2.2:3000/getAnnouncement"
//            val client = OkHttpClient()
//            val request = Request.Builder().url(url).build()
//
//            client.newCall(request).enqueue(object : Callback {
//                override fun onFailure(call: Call?, e: IOException) {
//                    e.printStackTrace()
//                    handler.post(Runnable {
//                        Toast.makeText(
//                            requireActivity(),
//                            "An error occurred while getting an announcement",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    })
//                }
//
//                @Throws(IOException::class)
//                override fun onResponse(call: Call?, response: Response) {
//                    if (response.isSuccessful) {
//                        val responseData = response.body!!.string()
//                        try {
//                            val announcement =
//                                JSONObject(responseData)
//                            val title = announcement.getString("title")
//                            val content = announcement.getString("content")
//
//                            handler.post(Runnable {
//                                showNotification(title, content)
//                            })
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    }
//                }
//            })
//        }

//    fun showNotification(title: String?, content: String?) {
//        if (Build.VERSION.SDK_INT >= 26) {
//            createNotificationChannel()
//        }
//
//        val builder = NotificationCompat.Builder(requireContext(), "announcement")
//            .setSmallIcon(drawable.ic_dialog_info)
//            .setContentTitle(title).setContentText(content)
//            .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true)
//
//        val notificationManager = NotificationManagerCompat.from(requireContext())
//        if (ActivityCompat.checkSelfPermission(
//                requireActivity(),
//                Manifest.permission.POST_NOTIFICATIONS
//            ) != PackageManager.PERMISSION_GRANTED
//        ) {
//            task = "showNotification"
//            this.title = title
//            this.content = content
//            requestPermission()
//            return
//        }
//        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
//    }

//    fun createNotificationChannel() {
//        if (Build.VERSION.SDK_INT >= 26) {
//            val name: CharSequence = "Announcement Channel"
//            val description = "Channel for displaying announcements."
//            val importance = NotificationManager.IMPORTANCE_HIGH
//            val channel = NotificationChannel("announcement", name, importance)
//            channel.setDescription(description)
//
//            val notificationManager =
//                requireContext().getSystemService<NotificationManager?>(NotificationManager::class.java)
//            if (notificationManager != null) {
//                notificationManager.createNotificationChannel(channel)
//            }
//        }
//    }

//    fun showOptions(marker: Marker) {
//        val builder = AlertDialog.Builder(requireActivity())
//        val markerOptionsView = getLayoutInflater().inflate(R.layout.custom_dialoglayout, null)
//        builder.setView(markerOptionsView)
//
//        val title = markerOptionsView.findViewById<TextView>(R.id.title)
//        val description = markerOptionsView.findViewById<TextView>(R.id.description)
//        val btn1 = markerOptionsView.findViewById<Button>(R.id.btn1)
//        val btn2 = markerOptionsView.findViewById<Button>(R.id.btn2)
//
//        title.setText(marker.getTitle())
//        description.setText(marker.getSnippet())
//
//        val dialog = builder.create()
//
//        if (role == "admin") {
//            btn1.setText("Generate report")
//            btn1.setOnClickListener(object : View.OnClickListener {
//                override fun onClick(view: View?) {
//                    dialog.dismiss()
//                    generateReport()
//                }
//            })
//            btn2.setText("Send announcements")
//            btn2.setOnClickListener(object : View.OnClickListener {
//                override fun onClick(view: View?) {
//                    dialog.dismiss()
//                    setAnnouncement()
//                }
//            })
//        } else if (role == "manager") {
//            btn1.setText("Download lists")
//            btn1.setOnClickListener(object : View.OnClickListener {
//                override fun onClick(view: View?) {
//                    dialog.dismiss()
//                    acquireLists()
//                }
//            })
//            btn2.setText("Register for volunteer")
//            btn2.setOnClickListener(object : View.OnClickListener {
//                override fun onClick(view: View?) {
//                    dialog.dismiss()
//                    showVolunteerForm()
//                }
//            })
//        } else {
//            btn1.setText("Register for donation")
//            btn1.setOnClickListener(object : View.OnClickListener {
//                override fun onClick(view: View?) {
//                    dialog.dismiss()
//                    showPopup()
//                }
//            })
//            btn2.setVisibility(View.GONE)
//        }
//        dialog.show()
//    }

//    fun getLocation(callback: LocationCallback) {
//        if (ActivityCompat.checkSelfPermission(
//                requireActivity(),
//                Manifest.permission.ACCESS_FINE_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
//                requireActivity(),
//                Manifest.permission.ACCESS_COARSE_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED
//        ) {
//            return
//        }
//        fusedLocationClient!!.getLastLocation()
//            .addOnSuccessListener(requireActivity(), object : OnSuccessListener<Location?> {
//                override fun onSuccess(location: Location?) {
//                    if (location != null) {
//                        callback.onLocationReceived(
//                            LatLng(
//                                location.getLatitude(),
//                                location.getLongitude()
//                            )
//                        )
//                    } else {
//                        callback.onLocationReceived(null)
//                    }
//                }
//            })
//    }

//    fun calculateRoute(location: LatLng, destination: LatLng) {
//        val url =
//            "https://maps.googleapis.com/maps/api/directions/json?origin=" + location.latitude + "," + location.longitude +
//                    "&destination=" + destination.latitude + "," + destination.longitude + "&key=" + getResources().getString(
//                R.string.google_maps_key
//            )
//
//        val client = OkHttpClient()
//        val request = Request.Builder().url(url).build()
//
//        client.newCall(request).enqueue(object : Callback {
//            fun onFailure(call: Call?, e: IOException) {
//                e.printStackTrace()
//                handler.post(Runnable {
//                    Toast.makeText(
//                        requireActivity(),
//                        "Failed to get route to the marker.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                })
//            }
//
//            @Throws(IOException::class)
//            fun onResponse(call: Call?, response: Response) {
//                if (response.isSuccessful) {
//                    val jsonResponse = response.body!!.string()
//                    try {
//                        val jsonObject = JSONObject(jsonResponse)
//                        val routes = jsonObject.getJSONArray("routes")
//                        if (routes.length() > 0) {
//                            val route = routes.getJSONObject(0)
//                            val legs = route.getJSONArray("legs").getJSONObject(0)
//                            val steps = legs.getJSONArray("steps")
//
//                            val path: MutableList<LatLng?> = ArrayList<LatLng?>()
//                            for (i in 0..<steps.length()) {
//                                val step = steps.getJSONObject(i)
//                                val endLocation = step.getJSONObject("end_location")
//                                val stepLatLng = LatLng(
//                                    endLocation.getDouble("lat"),
//                                    endLocation.getDouble("lng")
//                                )
//                                path.add(stepLatLng)
//                            }
//
//                            handler.post(Runnable {
//                                val polylineOptions =
//                                    PolylineOptions().addAll(path).color(Color.BLUE).width(10f)
//                                mMap!!.addPolyline(polylineOptions)
//                            })
//                        }
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
//                }
//            }
//        })
//    }

    override fun onMapReady(googleMap: GoogleMap) {
//        mMap = googleMap
//        val defaultLocation = LatLng(10.72897806787983, 106.69452330507362)
//        mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 15f))
//        mMap!!.getUiSettings().setZoomControlsEnabled(true)
//        mMap!!.getUiSettings().setCompassEnabled(true)
//        if (ActivityCompat.checkSelfPermission(
//                requireActivity(),
//                Manifest.permission.ACCESS_FINE_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
//                requireActivity(),
//                Manifest.permission.ACCESS_COARSE_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED
//        ) {
//            task = "getMyLocation"
//            requestPermission()
//            return
//        }
//        mMap!!.setMyLocationEnabled(true)
//        this.allMarkers
//
//        mMap!!.setOnMyLocationButtonClickListener(object : OnMyLocationButtonClickListener {
//            override fun onMyLocationButtonClick(): Boolean {
//                isLocationBtnPressed = true
//                return false
//            }
//        })
//
//        mMap!!.setOnMarkerClickListener(object : OnMarkerClickListener {
//            override fun onMarkerClick(marker: Marker): Boolean {
//                val markerName = marker.getTitle()
//                getMarker(markerName!!, marker)
//                if (isLocationBtnPressed) {
//                    getLocation(object : LocationCallback {
//                        override fun onLocationReceived(location: LatLng?) {
//                            if (location != null) {
//                                calculateRoute(location, marker.getPosition())
//                            } else {
//                                Toast.makeText(
//                                    requireActivity(),
//                                    "Failed getting current location.",
//                                    Toast.LENGTH_SHORT
//                                ).show()
//                            }
//                        }
//                    })
//                }
//                return true
//            }
//        })
//
//        if (role == "admin") {
//            mMap!!.setOnMapLongClickListener(object : OnMapLongClickListener {
//                override fun onMapLongClick(latLng: LatLng) {
//                    createMarker(latLng)
//                }
//            })
//        }
    }
}