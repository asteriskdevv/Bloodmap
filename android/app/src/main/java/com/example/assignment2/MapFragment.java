package com.example.assignment2;

import android.R.drawable;
import android.Manifest;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.assignment2.R;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.OkHttpClient;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private String title;
    private String content;
    private FusedLocationProviderClient fusedLocationClient;
    private boolean isLocationBtnPressed = false;
    private String task;
    private String reportContent;
    private String role;
    private String id;
    private int mId;
    private GoogleMap mMap;
    private Handler handler = new Handler(Looper.getMainLooper());
    private final OkHttpClient client = new OkHttpClient();


    public MapFragment() {

    }

    public interface LocationCallback {
        void onLocationReceived(LatLng location);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if(getArguments() != null) {
            role = getArguments().getString("role");
            id = getArguments().getString("id");
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
            Toast.makeText(requireActivity(), role, Toast.LENGTH_SHORT).show();
        }
        if(role.equals("user")) {
            getAnnouncement();
        }
    }

    public void getAllMarkers() {
        String url = "Http://10.0.2.2:3000/allmarkers";
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "An error occurred while loading the markers", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    String responseData = response.body().string();
                    try {
                        JSONArray markers = new JSONArray(responseData);
                        handler.post(() -> {
                            for(int i=0; i<markers.length(); i++) {
                                try {
                                    JSONObject marker = markers.getJSONObject(i);
                                    String name = marker.getString("name");
                                    double latitude = marker.getDouble("latitude");
                                    double longitude = marker.getDouble("longitude");
                                    String description = marker.getString("description");
                                    LatLng markerLocation = new LatLng(latitude, longitude);

                                    mMap.addMarker(new MarkerOptions().position(markerLocation).title(name).snippet(description));
                                } catch(JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                    } catch(JSONException e) {
                        e.printStackTrace();
                    }
                } else {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "An error occurred while loading the markers", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    public void getMarker(String markerName, final Marker marker) {
        String url = "Http://10.0.2.2:3000/marker/" + markerName;
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "An error occurred while loading the information", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    try {
                        String responseData = response.body().string();
                        JSONObject jsonObject = new JSONObject(responseData);
                        String title = jsonObject.getString("name");
                        String description = jsonObject.optString("description");
                        if(description.equals("null")) {
                            description = "No description is provided.";
                        }
                        final String descriptionFinal = description;
                        mId = jsonObject.getInt("id");

                        handler.post(() -> {
                            marker.setTitle(title);
                            marker.setSnippet(descriptionFinal);
                            showOptions(marker);
                        });

                    } catch(JSONException e) {
                        e.printStackTrace();
                    }
                } else {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "An error occurred while loading the marker", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    public void requestPermission() {
        ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.POST_NOTIFICATIONS}, 1);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode == 1) {
            boolean allGranted = true;
            for(int i=0; i<grantResults.length; i++) {
                if(grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if(allGranted) {
                if(task.equals("generateReport")) {
                    exportFile(reportContent);
                } else if(task.equals("acquireLists")) {
                    exportFile(reportContent);
                } else if(task.equals("getMyLocation")) {
                    if (ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    mMap.setMyLocationEnabled(true);
                } else if (task.equals("showNotification")) {
                    showNotification(this.title, this.content);
                }
            }
        }
    }

    public void createMarker(LatLng latLng) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setTitle("Marker generate form");

        View popupView = getLayoutInflater().inflate(R.layout.layout_popup, null);
        EditText nameField = popupView.findViewById(R.id.name);
        EditText descriptionField = popupView.findViewById(R.id.blood_type);

        descriptionField.setHint("description");
        builder.setView(popupView);
        builder.setPositiveButton("Create", (dialog, which) -> {
            String markerName = nameField.getText().toString();
            String description = descriptionField.getText().toString();
            if(markerName.isEmpty() || description.isEmpty()) {
                Toast.makeText(requireActivity(), "Either name or description is empty.", Toast.LENGTH_SHORT).show();
            } else {
                MarkerOptions markerOptions = new MarkerOptions().position(latLng).title(markerName).snippet(description);
                mMap.addMarker(markerOptions);
                setMarker(markerName, description, latLng);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public void setMarker(String markerName, String description, LatLng latLng) {
        String url = "http://10.0.2.2:3000/setMarker";
        double latitude = latLng.latitude;
        double longitude = latLng.longitude;
        OkHttpClient client = new OkHttpClient();
        JSONObject jsonObject = new JSONObject();

        try {
            jsonObject.put("name", markerName);
            jsonObject.put("description", description);
            jsonObject.put("latitude", latitude);
            jsonObject.put("longitude", longitude);
        } catch(JSONException e) {
            e.printStackTrace();
            Toast.makeText(requireActivity(), "An error occurred while adding the marker.", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestBody requestBody = RequestBody.create(jsonObject.toString(), MediaType.parse("application/json"));
        Request request = new Request.Builder().url(url).post(requestBody).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "An error occurred while adding the marker", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "Marker added successfully.", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "An error occurred while adding the marker", Toast.LENGTH_SHORT).show();
                    });
                }
                response.body().close();
            }

        });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_map, container, false);
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if(mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
        return rootView;
    }

    public void showPopup() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setTitle("Registration form");

        View popupView = getLayoutInflater().inflate(R.layout.layout_popup, null);
        EditText nameField = popupView.findViewById(R.id.name);
        EditText bloodTypeField = popupView.findViewById(R.id.blood_type);

        builder.setView(popupView);
        builder.setPositiveButton("Submit", (dialog, which) -> {
            String name = nameField.getText().toString();
            String bloodType = bloodTypeField.getText().toString();
            if(name.isEmpty() || bloodType.isEmpty()) {
                Toast.makeText(requireActivity(), "Either name or blood type is empty.", Toast.LENGTH_SHORT).show();
            } else {
                submit(name, bloodType);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public void submit(String name, String bloodType) {
        String url = "http://10.0.2.2:3000/donation";
        String userId = id;
        int markerId = mId;

        OkHttpClient client = new OkHttpClient();
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("user_id", userId);
            jsonObject.put("marker_id", markerId);
            jsonObject.put("name", name);
            jsonObject.put("blood_type", bloodType);
        } catch(JSONException e) {
            e.printStackTrace();
            return;
        }

        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Request request = new Request.Builder().url(url).post(requestBody).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "A network error occurred." + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "Donation registration submitted.", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "An Error occurred. " + response.code() + response.message(), Toast.LENGTH_LONG).show();
                    });
                }
            }
        });
    }

    public void generateReport() {
        String url = "http://10.0.2.2:3000/report/" + mId;
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "An error occurred while generating the report.", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    try {
                        String responseData = response.body().string();
                        JSONArray bloodTypesArray = new JSONArray(responseData);

                        StringBuilder bloodTypeDetails = new StringBuilder();
                        double totalBloodVolume = 0;
                        int totalDonors = 0;

                        for(int i=0; i<bloodTypesArray.length(); i++) {
                            JSONObject bloodType = bloodTypesArray.getJSONObject(i);

                            String bloodTypeName = bloodType.getString("bloodType");
                            int bloodTypeCount = bloodType.getInt("totalDonors");
                            double bloodVolume = bloodType.getDouble("totalBloodVolume");

                            totalDonors = totalDonors + bloodTypeCount;
                            totalBloodVolume = totalBloodVolume + bloodVolume;

                            bloodTypeDetails.append(bloodTypeName).append(": ").append(bloodTypeCount).append(" donors, ").append(bloodVolume).append(" L\n");
                        }

                        String report = "Bloodbank ID: " + mId + "\n" +
                                "Total Donors: " + totalDonors + "\n" +
                                "Total Blood Volume: " + totalBloodVolume + " L\n" +
                                "Blood Types:\n" + bloodTypeDetails.toString();
                        task = "generateReport";
                        versionCheck(report);
                    } catch(JSONException e) {
                        e.printStackTrace();
                        handler.post(() -> {
                            Toast.makeText(requireActivity(), "An error occurred while parsing the report.", Toast.LENGTH_SHORT).show();
                        });
                    }
                } else {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "An error occurred while loading the report.", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    public void versionCheck(String report) {
        if(Build.VERSION.SDK_INT <= 28) {
            if(hasWritePermission()) {
                exportFile(report);
            } else {
                reportContent = report;
                requestPermission();
            }
        } else {
            exportViaMediaStore(report);
        }
    }

    public boolean hasWritePermission() {
        return ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    public void exportViaMediaStore(String report) {
        String filename = "";
        if(task.equals("generateReport")) {
            filename = "donation_report.txt";
        } else if(task.equals("acquireLists")) {
            filename = "donation_list.txt";
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Uri uri = requireActivity().getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
            if(uri != null) {
                try {
                    OutputStream outputStream = requireActivity().getContentResolver().openOutputStream(uri);
                    if(outputStream != null) {
                        outputStream.write(report.getBytes());
                        outputStream.close();
                        handler.post(() -> {
                            Snackbar.make(requireView(), "Report successfully generated. The report can be found in the downloads directory.", Snackbar.LENGTH_LONG).show();
                        });
                    }
                } catch(IOException e) {
                    e.printStackTrace();
                    handler.post(() -> {
                        Snackbar.make(requireView(), "An error occurred while saving the report.", Snackbar.LENGTH_LONG).show();
                    });
                }
            }
        }
    }

    public void exportFile(String report) {
        String filename = "";
        if(task.equals("generateReport")) {
            filename = "donation_report.txt";
        } else if(task.equals("acquireLists")) {
            filename = "donation_list.txt";
        }
        File directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(directory, filename);

        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(report.getBytes());
            handler.post(() -> {
                Toast.makeText(requireActivity(), "Report/list successfully generated. The report can be found in the downloads directory.", Toast.LENGTH_LONG).show();
            });
        } catch(IOException e) {
            e.printStackTrace();
            handler.post(() -> {
                Toast.makeText(requireActivity(), "An error occurred while saving the report/list.", Toast.LENGTH_SHORT).show();
            });
        }
    }

    public void acquireLists() {
        String url = "http://10.0.2.2:3000/download/" + mId;
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "An error occurred while getting lists", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    try {
                        String responseData = response.body().string();
                        JSONArray jsonArray = new JSONArray(responseData);

                        StringBuilder builder = new StringBuilder();
                        builder.append("Donation list\n");
                        builder.append("-------------------\n");
                        for(int i=0; i<jsonArray.length(); i++) {
                            JSONObject user = jsonArray.getJSONObject(i);
                            String userId = user.getString("userId");
                            String userName = user.getString("userName");
                            String bloodType = user.getString("bloodType");

                            builder.append("user Id: ").append(userId).append("\n");
                            builder.append("Name: ").append(userName).append("\n");
                            builder.append("Blood Type: ").append(bloodType).append("\n");
                            builder.append("-------------------\n");
                        }
                        String report = builder.toString();
                        task = "acquireLists";
                        versionCheck(report);
                    } catch(JSONException e) {
                        e.printStackTrace();
                        handler.post(() -> {
                            Toast.makeText(requireActivity(), "An error occurred while parsing the list.", Toast.LENGTH_LONG).show();
                        });
                    }
                } else {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "An error occurred while acquiring the result.", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    public void showVolunteerForm() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setTitle("Volunteer registration form");

        View popupView = getLayoutInflater().inflate(R.layout.layout_popup, null);
        EditText nameField = popupView.findViewById(R.id.name);
        EditText dateField = popupView.findViewById(R.id.blood_type);

        dateField.setHint("date ex/20241221");
        builder.setView(popupView);
        builder.setPositiveButton("Submit", (dialog, which) -> {
            String name = nameField.getText().toString();
            String date = dateField.getText().toString();
            if(name.isEmpty() || date.isEmpty()) {
                Toast.makeText(requireActivity(), "Either name or date is empty.", Toast.LENGTH_SHORT).show();
            } else {
                registerVolunteer(name, date);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public void registerVolunteer(String name, String date) {
        String url = "http://10.0.2.2:3000/volunteer/" + mId;
        OkHttpClient client = new OkHttpClient();
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("name", name);
            jsonObject.put("date", date);
        } catch(JSONException e) {
            e.printStackTrace();
        }

        RequestBody requestBody = RequestBody.create(jsonObject.toString(), MediaType.parse("application/json"));
        Request request = new Request.Builder().url(url).post(requestBody).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "An error occurred while requesting to the server.", Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "Volunteer registration succeed.", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "An error occurred while registering as volunteer.", Toast.LENGTH_SHORT).show();
                    });
                }
                response.body().close();
            }
        });
    }

    public void setAnnouncement() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setTitle("Set announcement");

        View popupView = getLayoutInflater().inflate(R.layout.layout_popup, null);
        EditText titleField = popupView.findViewById(R.id.name);
        EditText contentField = popupView.findViewById(R.id.blood_type);

        titleField.setHint("title");
        contentField.setHint("announcement content");
        builder.setView(popupView);
        builder.setPositiveButton("Send", (dialog, which) -> {
            String title = titleField.getText().toString();
            String content = contentField.getText().toString();
            if(title.isEmpty() || content.isEmpty()) {
                Toast.makeText(requireActivity(), "Either title or content is empty.", Toast.LENGTH_SHORT).show();
            } else {
                sendAnnouncement(title, content);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public void sendAnnouncement(String title, String content) {
        String url = "http://10.0.2.2:3000/setAnnouncement";
        OkHttpClient client = new OkHttpClient();
        JSONObject jsonObject = new JSONObject();

        try {
            jsonObject.put("title", title);
            jsonObject.put("content", content);
        } catch(JSONException e) {
            e.printStackTrace();
            Log.d("JSON Error", "JSON error occurred");
            return;
        }

        RequestBody requestBody = RequestBody.create(jsonObject.toString(), MediaType.get("application/json"));
        Request request = new Request.Builder().url(url).post(requestBody).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "An error occurred while setting an announcement.", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    handler.post(() -> {
                       Toast.makeText(requireActivity(), "Announcement set successfully.", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    handler.post(() -> {
                        Toast.makeText(requireActivity(), "An error occurred while setting an announcement.", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    public void getAnnouncement() {
        String url = "http://10.0.2.2:3000/getAnnouncement";
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "An error occurred while getting an announcement", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    String responseData = response.body().string();
                    try {
                        JSONObject announcement = new JSONObject(responseData);
                        String title = announcement.getString("title");
                        String content = announcement.getString("content");

                        handler.post(() -> {
                            showNotification(title, content);
                        });
                    } catch(JSONException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    public void showNotification(String title, String content) {
        if(Build.VERSION.SDK_INT >= 26) {
            createNotificationChannel();
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(requireContext(), "announcement").setSmallIcon(drawable.ic_dialog_info)
                .setContentTitle(title).setContentText(content).setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(requireContext());
        if (ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            task = "showNotification";
            this.title = title;
            this.content = content;
            requestPermission();
            return;
        }
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    public void createNotificationChannel() {
        if(Build.VERSION.SDK_INT >= 26) {
            CharSequence name = "Announcement Channel";
            String description = "Channel for displaying announcements.";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("announcement", name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = requireContext().getSystemService(NotificationManager.class);
            if(notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public void showOptions(Marker marker) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        View markerOptionsView = getLayoutInflater().inflate(R.layout.custom_dialoglayout, null);
        builder.setView(markerOptionsView);

        TextView title = markerOptionsView.findViewById(R.id.title);
        TextView description = markerOptionsView.findViewById(R.id.description);
        Button btn1 = markerOptionsView.findViewById(R.id.btn1);
        Button btn2 = markerOptionsView.findViewById(R.id.btn2);

        title.setText(marker.getTitle());
        description.setText(marker.getSnippet());

        AlertDialog dialog = builder.create();

        if(role.equals("admin")) {
            btn1.setText("Generate report");
            btn1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.dismiss();
                    generateReport();
                }
            });
            btn2.setText("Send announcements");
            btn2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.dismiss();
                    setAnnouncement();
                }
            });
        } else if(role.equals("manager")) {
            btn1.setText("Download lists");
            btn1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.dismiss();
                    acquireLists();
                }
            });
            btn2.setText("Register for volunteer");
            btn2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.dismiss();
                    showVolunteerForm();
                }
            });
        } else {
            btn1.setText("Register for donation");
            btn1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialog.dismiss();
                    showPopup();
                }
            });
            btn2.setVisibility(View.GONE);
        }
        dialog.show();
    }

    public void getLocation(final LocationCallback callback) {
        if (ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
             return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(requireActivity(), new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                if(location != null) {
                    callback.onLocationReceived(new LatLng(location.getLatitude(), location.getLongitude()));
                } else {
                    callback.onLocationReceived(null);
                }
            }
        });
    }

    public void calculateRoute(LatLng location, LatLng destination) {
        String url = "https://maps.googleapis.com/maps/api/directions/json?origin=" + location.latitude + "," + location.longitude +
                "&destination=" + destination.latitude + "," + destination.longitude + "&key=" + getResources().getString(R.string.google_maps_key);

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                handler.post(() -> {
                    Toast.makeText(requireActivity(), "Failed to get route to the marker.", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    String jsonResponse = response.body().string();
                    try {
                        JSONObject jsonObject = new JSONObject(jsonResponse);
                        JSONArray routes = jsonObject.getJSONArray("routes");
                        if(routes.length()>0) {
                            JSONObject route = routes.getJSONObject(0);
                            JSONObject legs = route.getJSONArray("legs").getJSONObject(0);
                            JSONArray steps = legs.getJSONArray("steps");

                            List<LatLng> path = new ArrayList<>();
                            for(int i=0; i<steps.length(); i++) {
                                JSONObject step = steps.getJSONObject(i);
                                JSONObject endLocation = step.getJSONObject("end_location");
                                LatLng stepLatLng = new LatLng(endLocation.getDouble("lat"), endLocation.getDouble("lng"));
                                path.add(stepLatLng);
                            }

                            handler.post(() -> {
                                PolylineOptions polylineOptions = new PolylineOptions().addAll(path).color(Color.BLUE).width(10);
                                mMap.addPolyline(polylineOptions);
                            });
                        }
                    } catch(Exception e) {
                        e.printStackTrace();
                    }
                }

            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        LatLng defaultLocation = new LatLng(10.72897806787983, 106.69452330507362);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 15));
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        if (ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            task = "getMyLocation";
            requestPermission();
            return;
        }
        mMap.setMyLocationEnabled(true);
        getAllMarkers();

        mMap.setOnMyLocationButtonClickListener(new GoogleMap.OnMyLocationButtonClickListener() {
            @Override
            public boolean onMyLocationButtonClick() {
                isLocationBtnPressed = true;
                return false;
            }
        });

        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(Marker marker) {
                String markerName = marker.getTitle();
                getMarker(markerName, marker);
                if(isLocationBtnPressed) {
                    getLocation(new LocationCallback() {
                        @Override
                        public void onLocationReceived(LatLng location) {
                            if(location != null) {
                                calculateRoute(location, marker.getPosition());
                            } else {
                                Toast.makeText(requireActivity(), "Failed getting current location.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                }
                return true;
            }
        });

        if(role.equals("admin")) {
            mMap.setOnMapLongClickListener(new GoogleMap.OnMapLongClickListener() {
                @Override
                public void onMapLongClick(LatLng latLng) {
                    createMarker(latLng);
                }
            });
        }
    }
}