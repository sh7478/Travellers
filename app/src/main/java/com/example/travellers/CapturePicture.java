package com.example.travellers;

import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import java.io.ByteArrayOutputStream;
import com.google.firebase.firestore.Blob;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CapturePicture extends AppCompatActivity {

    private static final int REQUEST_CAMERA = 302;
    ImageView imageView;
    TextView statusTv;
    String lastFileName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_capture_picture);
        imageView = findViewById(R.id.imageView);
        statusTv = findViewById(R.id.statusTv);
    }

    public void capture(View view) {
        Intent si = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            startActivityForResult(si, REQUEST_CAMERA);
        } catch (ActivityNotFoundException e) {
            statusTv.setText("No camera app found");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CAMERA && resultCode == RESULT_OK && data != null) {
            Bitmap image = (Bitmap) data.getExtras().get("data");

            uploadBitmap(image);
        }
    }

    private void uploadBitmap(Bitmap image) {
        String fileName = UUID.randomUUID().toString() + ".jpg";

        ProgressDialog pd = new ProgressDialog(this);
        pd.setTitle("Uploading...");
        pd.show();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        image.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] imageBytes = baos.toByteArray();

        int qual = 100;
        while (imageBytes.length > 1048500 && qual > 5) {
            qual -= 5;
            baos = new ByteArrayOutputStream();
            image.compress(Bitmap.CompressFormat.JPEG, qual, baos);
            imageBytes = baos.toByteArray();
        }

        Map<String, Object> imageMap = new HashMap<>();
        imageMap.put("imageName", fileName);
        imageMap.put("imageData", Blob.fromBytes(imageBytes));

        FBref.refImages.document(fileName).set(imageMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        pd.dismiss();
                        lastFileName = fileName;
                        statusTv.setText("picture uploaded");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        pd.dismiss();
                        statusTv.setText("Upload failed: " + e.getMessage());
                    }
                });
    }

    public void download(View view) {
        if (lastFileName == null) {
            statusTv.setText("picture havent been uploaded");
            return;
        }

        statusTv.setText("loading picture");
        DocumentReference docRef = FBref.refImages.document(lastFileName);
        docRef.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot docSnapshot) {
                if (docSnapshot.exists()) {
                    byte[] bytes = docSnapshot.getBlob("imageData").toBytes();
                    Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    imageView.setImageBitmap(bitmap);
                    statusTv.setText("picture loaded");
                } else {
                    statusTv.setText("picture not found");
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                statusTv.setText("loading failed" + e.getMessage());
            }
        });
    }
}