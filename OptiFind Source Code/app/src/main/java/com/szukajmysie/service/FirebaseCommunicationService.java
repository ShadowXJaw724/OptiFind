package com.szukajmysie.service;

import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.szukajmysie.model.Command;

public class FirebaseCommunicationService {

    private final DatabaseReference database;

    public FirebaseCommunicationService() {
        // Pobieramy referencję do głównej bazy danych Firebase
        this.database = FirebaseDatabase.getInstance().getReference();
    }

    /**
     * Wysyła polecenie do bazy danych Firebase.
     * @param cmd Obiekt polecenia do wysłania.
     * @param targetId ID odbiorcy (np. "P2" lub "ALL").
     */
    public void sendCommand(Command cmd, String targetId) {
        if (cmd == null || targetId == null) return;
        
        // Zapisujemy polecenie w ścieżce "commands/{commandId}"
        DatabaseReference cmdRef = database.child("commands").child(cmd.getId());
        
        // Ustawiamy dodatkowe pole toId, żeby uczestnik wiedział, do kogo to jest
        cmdRef.child("toId").setValue(targetId);
        cmdRef.child("id").setValue(cmd.getId());
        cmdRef.child("type").setValue(cmd.getType().name());
        cmdRef.child("text").setValue(cmd.getText());
        cmdRef.child("status").setValue("SENT");
    }

    /**
     * Nasłuchuje odpowiedzi na konkretne polecenie.
     * @param commandId ID polecenia, na które czekamy.
     * @param callback Interfejs wywoływany po otrzymaniu odpowiedzi.
     */
    public void listenForResponse(String commandId, ResponseCallback callback) {
        if (commandId == null || callback == null) return;

        DatabaseReference responseRef = database.child("responses").child(commandId);
        
        responseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String text = snapshot.child("text").getValue(String.class);
                    String status = snapshot.child("status").getValue(String.class);
                    
                    if (text != null && status != null) {
                        callback.onResponseReceived(text, status);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onResponseReceived("Błąd bazy danych: " + error.getMessage(), "ERROR");
            }
        });
    }

    /**
     * Interfejs callbacku do obsługi otrzymanych odpowiedzi.
     */
    public interface ResponseCallback {
        void onResponseReceived(String text, String status);
    }
}