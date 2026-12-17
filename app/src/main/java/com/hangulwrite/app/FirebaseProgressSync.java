
package com.hangulwrite.app;

import android.content.Context;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class FirebaseProgressSync {

    private static final String TAG = "HangulWriteFirebase";

    private FirebaseProgressSync() {}

    // Menghapus progres dari Firebase
    public static void reset() {
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();

            if (auth.getCurrentUser() == null) {
                return;
            }

            String uid = auth.getCurrentUser().getUid();

            FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .collection("progress")
                    .document("hangulwrite")
                    .delete()
                    .addOnFailureListener(e ->
                            Log.e(TAG, "Gagal menghapus progres Firebase", e));

        } catch (Exception e) {
            Log.e(TAG, "Firebase reset error", e);
        }
    }

    // Sinkronisasi progres belajar
    public static void sync(Context context, Set<String> completedIds) {

        final FirebaseAuth auth;

        try {
            auth = FirebaseAuth.getInstance();
        } catch (Exception e) {
            Log.w(TAG, "Firebase belum dikonfigurasi", e);
            return;
        }

        Runnable write = () -> save(auth.getUid(), completedIds, context);

        if (auth.getCurrentUser() != null) {
            write.run();
        } else {
            auth.signInAnonymously()
                    .addOnSuccessListener(result -> write.run())
                    .addOnFailureListener(e ->
                            Log.w(TAG, "Login Firebase gagal", e));
        }
    }

    private static void save(String uid, Set<String> ids, Context context) {

        if (uid == null) return;

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("progress")
                .document("hangulwrite")
                .get()
                .addOnSuccessListener(snapshot -> {

                    Set<String> merged = new HashSet<>(ids);

                    Object old = snapshot.get("completedLessonIds");

                    if (old instanceof java.util.List) {
                        for (Object value : (java.util.List<?>) old) {
                            if (value != null) {
                                merged.add(String.valueOf(value));
                            }
                        }
                    }

                    if (context != null) {
                        context.getApplicationContext()
                                .getSharedPreferences(
                                        "progres_hangulwrite",
                                        Context.MODE_PRIVATE)
                                .edit()
                                .putStringSet("pelajaran_selesai", merged)
                                .apply();
                    }

                    Map<String, Object> data = new java.util.HashMap<>();

                    data.put("completedLessonIds", new ArrayList<>(merged));
                    data.put("updatedAt",
                            com.google.firebase.firestore.FieldValue.serverTimestamp());

                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .collection("progress")
                            .document("hangulwrite")
                            .set(data)
                            .addOnFailureListener(e ->
                                    Log.w(TAG, "Gagal menyimpan progres", e));
                })
                .addOnFailureListener(e ->
                        Log.w(TAG, "Gagal membaca progres", e));
    }
}
