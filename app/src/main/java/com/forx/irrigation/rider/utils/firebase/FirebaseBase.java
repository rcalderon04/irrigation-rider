package com.forx.irrigation.rider.utils.firebase;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

@SuppressWarnings("unused")
class FirebaseBase {

    private FirebaseFirestore database;

    FirebaseBase() {
        database = FirebaseFirestore.getInstance();
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                .build();
        database.setFirestoreSettings(settings);
    }

    //Collections
    Task<DocumentReference> addDataToCollection(String collection, Object data) {
        return database.collection(collection).add(data);
    }

    void addDataToSubCollection(String collection, String document, String subCollection, Object data) {
        database.collection(collection).document(document).collection(subCollection).add(data);
    }

    void getCollection(String collection, EventListener<QuerySnapshot> listener) {
        database.collection(collection).addSnapshotListener(listener);
    }

    void getCollectionOnce(String collection, OnCompleteListener<QuerySnapshot> listener) {
        database.collection(collection).get().addOnCompleteListener(listener);
    }

    void getSubCollection(String collection, String document, String subCollection, EventListener<QuerySnapshot> listener) {
        database.collection(collection).document(document).collection(subCollection).addSnapshotListener(listener);
    }

    void getSubCollectionOnce(String collection, String document, String subCollection, OnCompleteListener<QuerySnapshot> listener) {
        database.collection(collection).document(document).collection(subCollection).get().addOnCompleteListener(listener);
    }

    //Querying
    void queryCollection(String collection, String key, Object value, EventListener<QuerySnapshot> listener) {
        database.collection(collection).whereEqualTo(key, value).addSnapshotListener(listener);
    }

    void queryCollectionOnce(String collection, String key, Object value, OnCompleteListener<QuerySnapshot> listener) {
        database.collection(collection).whereEqualTo(key, value).get().addOnCompleteListener(listener);
    }

    void querySubCollectionOnce(String collection, String document, String subCollection, String key, Object value, OnCompleteListener<QuerySnapshot> listener) {
        database.collection(collection).document(document).collection(subCollection).whereEqualTo(key, value).get().addOnCompleteListener(listener);
    }

    //Sort
    void queryCollectionSortOnce(String collection, String key, Object value, String orderBy, int limit, OnCompleteListener<QuerySnapshot> listener) {
        database.collection(collection).orderBy(orderBy, Query.Direction.DESCENDING).whereEqualTo(key, value).limit(limit).get().addOnCompleteListener(listener);
    }

    void getCollectionOncePaginate(String collection, DocumentSnapshot documentSnapshot, int limit, String orderBy, OnCompleteListener<QuerySnapshot> listener) {
        if (documentSnapshot == null) {
            database.collection(collection).orderBy(orderBy, Query.Direction.DESCENDING).limit(limit).get().addOnCompleteListener(listener);
        } else {
            database.collection(collection).orderBy(orderBy, Query.Direction.DESCENDING).startAfter(documentSnapshot).limit(limit).get().addOnCompleteListener(listener);
        }
    }

    void queryCollectionPaginate(String collection, String key, Object value, DocumentSnapshot documentSnapshot, int limit, String orderBy, EventListener<QuerySnapshot> listener) {
        if (documentSnapshot == null) {
            database.collection(collection).whereEqualTo(key, value).orderBy(orderBy, Query.Direction.DESCENDING).limit(limit).addSnapshotListener(listener);
        } else {
            database.collection(collection).whereEqualTo(key, value).orderBy(orderBy, Query.Direction.DESCENDING).startAfter(documentSnapshot).limit(limit).addSnapshotListener(listener);
        }
    }

    void queryCollectionOncePaginate(String collection, String key, Object value, DocumentSnapshot documentSnapshot, int limit, String orderBy, OnCompleteListener<QuerySnapshot> listener) {
        if (documentSnapshot == null) {
            database.collection(collection).whereEqualTo(key, value).orderBy(orderBy, Query.Direction.DESCENDING).limit(limit).get().addOnCompleteListener(listener);
        } else {
            database.collection(collection).whereEqualTo(key, value).orderBy(orderBy, Query.Direction.DESCENDING).startAfter(documentSnapshot).limit(limit).get().addOnCompleteListener(listener);
        }
    }

    void getSubCollectionPaginate(String collection, String document, String subCollection, DocumentSnapshot documentSnapshot, int limit, String orderBy, EventListener<QuerySnapshot> listener) {
        if (documentSnapshot == null) {
            database.collection(collection).document(document).collection(subCollection).orderBy(orderBy, Query.Direction.DESCENDING).limit(limit).addSnapshotListener(listener);
        } else {
            database.collection(collection).document(document).collection(subCollection).orderBy(orderBy, Query.Direction.DESCENDING).startAfter(documentSnapshot).limit(limit).addSnapshotListener(listener);
        }
    }

    void getSubCollectionOncePaginate(String collection, String document, String subCollection, DocumentSnapshot documentSnapshot, int limit, String orderBy, OnCompleteListener<QuerySnapshot> listener) {
        if (documentSnapshot == null) {
            database.collection(collection).document(document).collection(subCollection).orderBy(orderBy, Query.Direction.DESCENDING).limit(limit).get().addOnCompleteListener(listener);
        } else {
            database.collection(collection).document(document).collection(subCollection).orderBy(orderBy, Query.Direction.DESCENDING).startAfter(documentSnapshot).limit(limit).get().addOnCompleteListener(listener);
        }
    }

    //Merge Data
    void mergeDataToDocument(String collection, String document, Object data) {
        database.collection(collection).document(document).set(data, SetOptions.merge());
    }

    void mergeDataToSubDocument(String collection, String document, String subCollection, String subDocument, Object data) {
        database.collection(collection).document(document).collection(subCollection).document(subDocument).set(data, SetOptions.merge());
    }

    //Delete Data
    void deleteDocument(String collection, String document) {
        database.collection(collection).document(document).delete();
    }

    void deleteSubDocument(String collection, String document, String subCollection, String subDocument) {
        database.collection(collection).document(document).collection(subCollection).document(subDocument).delete();
    }
}