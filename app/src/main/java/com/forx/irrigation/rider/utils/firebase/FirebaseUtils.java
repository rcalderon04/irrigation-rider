package com.forx.irrigation.rider.utils.firebase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.forx.irrigation.rider.constructors.FarmerItem;
import com.forx.irrigation.rider.constructors.InventoryItem;
import com.forx.irrigation.rider.constructors.JobItem;
import com.forx.irrigation.rider.constructors.ManagerItem;
import com.forx.irrigation.rider.constructors.PriceModelItem;
import com.forx.irrigation.rider.constructors.RiderItem;
import com.forx.irrigation.rider.interfaces.FarmerQueryListener;
import com.forx.irrigation.rider.interfaces.FarmersQueryListener;
import com.forx.irrigation.rider.interfaces.InventoryItemQueryListener;
import com.forx.irrigation.rider.interfaces.InventoryQueryListener;
import com.forx.irrigation.rider.interfaces.JobQueryListener;
import com.forx.irrigation.rider.interfaces.JobsQueryListener;
import com.forx.irrigation.rider.interfaces.ManagerQueryListener;
import com.forx.irrigation.rider.interfaces.PriceModelQueryListener;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.interfaces.RidersQueryListener;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class FirebaseUtils extends FirebaseBase {

    private static String COLLECTION_MANAGERS = "managers";
    private static String COLLECTION_JOBS = "jobs";
    private static String COLLECTION_RIDERS = "riders";
    private static String COLLECTION_FARMERS = "farmers";
    private static String COLLECTION_INVENTORY = "inventory";
    private static String COLLECTION_PRICE_MODEL = "priceModel";

    public FirebaseUtils() {
        //No-op
    }

    //Add Data
    public void addManager(final ManagerItem manager) {
        addDataToCollection(COLLECTION_MANAGERS, manager).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                String managerKey = task.getResult().getId();
                manager.setKey(managerKey);
                updateManager(managerKey, manager);
            }
        });
    }

    public void addJob(final JobItem job) {
        addDataToCollection(COLLECTION_JOBS, job).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                String jobKey = task.getResult().getId();
                job.setKey(jobKey);
                updateJob(jobKey, job);
            }
        });
    }

    public void addRider(final RiderItem rider) {
        addDataToCollection(COLLECTION_RIDERS, rider).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                String riderKey = task.getResult().getId();
                rider.setKey(riderKey);
                updateRider(riderKey, rider);
            }
        });
    }

    public void addFarmer(final FarmerItem farmer) {
        addDataToCollection(COLLECTION_FARMERS, farmer).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                String farmerKey = task.getResult().getId();
                farmer.setKey(farmerKey);
                updateFarmer(farmerKey, farmer);
            }
        });
    }

    public void addInventory(final InventoryItem inventoryItem) {
        addDataToCollection(COLLECTION_INVENTORY, inventoryItem).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                String inventoryItemKey = task.getResult().getId();
                inventoryItem.setKey(inventoryItemKey);
                updateInventory(inventoryItemKey, inventoryItem);
            }
        });
    }

    //Merge Data
    private void updateManager(String managerKey, ManagerItem manager) {
        mergeDataToDocument(COLLECTION_MANAGERS, managerKey, manager);
    }

    public void updateJob(String jobKey, JobItem job) {
        mergeDataToDocument(COLLECTION_JOBS, jobKey, job);
    }

    public void updateRider(String riderKey, RiderItem rider) {
        mergeDataToDocument(COLLECTION_RIDERS, riderKey, rider);
    }

    private void updateFarmer(String farmerKey, FarmerItem farmer) {
        mergeDataToDocument(COLLECTION_FARMERS, farmerKey, farmer);
    }

    private void updateInventory(String inventoryKey, InventoryItem inventoryItem) {
        mergeDataToDocument(COLLECTION_INVENTORY, inventoryKey, inventoryItem);
    }

    //Get Data
    public void getPriceModel(final PriceModelQueryListener listener) {
        queryCollection(COLLECTION_PRICE_MODEL, "version", 0, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                PriceModelItem priceModel = null;

                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        priceModel = snapshot.toObject(PriceModelItem.class);
                    }
                }

                listener.onPriceModelQueryComplete(priceModel);
            }
        });
    }

    public void getManager(String managerKey, final ManagerQueryListener listener) {
        queryCollection(COLLECTION_MANAGERS, "key", managerKey, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                ManagerItem manager = null;

                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        manager = snapshot.toObject(ManagerItem.class);
                        manager.setKey(snapshot.getId());
                    }
                }

                listener.onManagerQueryComplete(manager);
            }
        });
    }

    public void getJob(String jobKey, final JobQueryListener listener) {
        queryCollection(COLLECTION_JOBS, "key", jobKey, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                JobItem job = null;

                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        job = snapshot.toObject(JobItem.class);
                        job.setKey(snapshot.getId());
                    }
                }

                listener.onJobQueryComplete(job);
            }
        });
    }

    public void getRider(String riderKey, final RiderQueryListener listener) {
        queryCollection(COLLECTION_RIDERS, "key", riderKey, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                RiderItem rider = null;

                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        rider = snapshot.toObject(RiderItem.class);
                        rider.setKey(snapshot.getId());
                    }
                }

                listener.onRiderQueryComplete(rider);
            }
        });
    }

    public void getFarmer(String farmerKey, final FarmerQueryListener listener) {
        queryCollection(COLLECTION_FARMERS, "key", farmerKey, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                FarmerItem farmer = null;

                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        farmer = snapshot.toObject(FarmerItem.class);
                        farmer.setKey(snapshot.getId());
                    }
                }

                listener.onFarmerQueryComplete(farmer);
            }
        });
    }

    public void getInventoryItem(String inventoryItemKey, final InventoryItemQueryListener listener) {
        queryCollection(COLLECTION_INVENTORY, "key", inventoryItemKey, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                InventoryItem inventoryItem = null;

                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        inventoryItem = snapshot.toObject(InventoryItem.class);
                        inventoryItem.setKey(snapshot.getId());
                    }
                }

                listener.onInventoryItemQueryComplete(inventoryItem);
            }
        });
    }

    public void getJobs(final JobsQueryListener listener) {
        getCollection(COLLECTION_JOBS, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                ArrayList<JobItem> jobs = new ArrayList<>();
                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        JobItem job = snapshot.toObject(JobItem.class);
                        jobs.add(job);
                    }
                }

                listener.onJobsQueryComplete(jobs);
            }
        });
    }

    public void getRiders(final RidersQueryListener listener) {
        getCollection(COLLECTION_RIDERS, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                ArrayList<RiderItem> riders = new ArrayList<>();
                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        RiderItem rider = snapshot.toObject(RiderItem.class);
                        riders.add(rider);
                    }
                }

                listener.onRidersQueryComplete(riders);
            }
        });
    }

    public void getFarmers(final FarmersQueryListener listener) {
        getCollection(COLLECTION_FARMERS, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                ArrayList<FarmerItem> farmers = new ArrayList<>();
                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        FarmerItem farmer = snapshot.toObject(FarmerItem.class);
                        farmers.add(farmer);
                    }
                }

                listener.onFarmersQueryComplete(farmers);
            }
        });
    }

    public void getInventory(final InventoryQueryListener listener) {
        getCollection(COLLECTION_INVENTORY, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot querySnapshot, FirebaseFirestoreException e) {
                ArrayList<InventoryItem> inventory = new ArrayList<>();
                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        InventoryItem inventoryItem = snapshot.toObject(InventoryItem.class);
                        inventory.add(inventoryItem);
                    }
                }

                listener.onInventoryQueryComplete(inventory);
            }
        });
    }

    //Query Data
    public void getRiderByBarCode(String barcode, final RiderQueryListener listener) {
        queryCollection(COLLECTION_RIDERS, "barcode", barcode, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot queryDocumentSnapshots, @Nullable FirebaseFirestoreException e) {
                RiderItem rider = null;

                if (queryDocumentSnapshots != null) {
                    List<DocumentSnapshot> documents = queryDocumentSnapshots.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        rider = snapshot.toObject(RiderItem.class);
                        rider.setKey(snapshot.getId());
                    }
                }

                listener.onRiderQueryComplete(rider);
            }
        });
    }

    public void getFarmerByBarCode(String barcode, final FarmerQueryListener listener) {
        queryCollection(COLLECTION_FARMERS, "barCode", barcode, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot queryDocumentSnapshots, @Nullable FirebaseFirestoreException e) {
                FarmerItem farmer = null;

                if (queryDocumentSnapshots != null) {
                    List<DocumentSnapshot> documents = queryDocumentSnapshots.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        farmer = snapshot.toObject(FarmerItem.class);
                        farmer.setKey(snapshot.getId());
                    }
                }

                listener.onFarmerQueryComplete(farmer);
            }
        });
    }

    public void getJobsByRider(String riderKey, final JobsQueryListener listener) {
        queryCollection(COLLECTION_JOBS, "riderKey", riderKey, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot queryDocumentSnapshots, @Nullable FirebaseFirestoreException e) {
                ArrayList<JobItem> jobs = new ArrayList<>();
                if (queryDocumentSnapshots != null) {
                    List<DocumentSnapshot> documents = queryDocumentSnapshots.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        JobItem job = snapshot.toObject(JobItem.class);
                        jobs.add(job);
                    }
                }

                listener.onJobsQueryComplete(jobs);
            }
        });
    }
}