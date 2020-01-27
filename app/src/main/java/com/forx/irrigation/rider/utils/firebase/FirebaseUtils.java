package com.forx.irrigation.rider.utils.firebase;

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
import com.forx.irrigation.rider.interfaces.TransactionQueryListener;
import com.forx.irrigation.rider.interfaces.TransactionsQueryListener;
import com.forx.irrigation.rider.models.FarmerItem;
import com.forx.irrigation.rider.models.InventoryItem;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.ManagerItem;
import com.forx.irrigation.rider.models.PriceModelItem;
import com.forx.irrigation.rider.models.RiderItem;
import com.forx.irrigation.rider.models.TransactionItem;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import static com.forx.irrigation.rider.utils.Utils.generateRandomId;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class FirebaseUtils extends FirebaseBase {

    //Production Collections
//    private static String COLLECTION_MANAGERS = "managers";
//    private static String COLLECTION_TRANSACTIONS = "transactions";
//    private static String COLLECTION_JOBS = "jobs";
//    private static String COLLECTION_RIDERS = "riders";
//    private static String COLLECTION_FARMERS = "farmers";
//    private static String COLLECTION_INVENTORY = "inventory";
//    private static String COLLECTION_PRICE_MODEL = "priceModel";

    //Testing Collections
    private static String COLLECTION_MANAGERS = "managers";
    private static String COLLECTION_TRANSACTIONS = "transactionsTest";
    private static String COLLECTION_JOBS = "jobsTest";
    private static String COLLECTION_RIDERS = "riders";
    private static String COLLECTION_FARMERS = "farmers";
    private static String COLLECTION_INVENTORY = "inventory";
    private static String COLLECTION_PRICE_MODEL = "priceModel";

    public FirebaseUtils() {
        //No-op
    }

    //Add Data
    public void addManager(final ManagerItem manager) {
        addDataToCollection(COLLECTION_MANAGERS, manager).addOnCompleteListener(task -> {
            String managerKey = task.getResult().getId();
            manager.setKey(managerKey);
            updateManager(managerKey, manager);
        });
    }

    public void addTransaction(final TransactionItem transaction) {
        addDataToCollection(COLLECTION_TRANSACTIONS, transaction).addOnCompleteListener(task -> {
            String transactionKey = task.getResult().getId();
            transaction.setKey(transactionKey);
            updateTransaction(transactionKey, transaction);
        });
    }

    public void createJob(TransactionItem transaction) {
        JobItem job = new JobItem(transaction);
        addJob(job, transaction);
    }

    private void addJob(final JobItem job, TransactionItem transaction) {
        job.setKey(generateRandomId());
        addDataToCollection(COLLECTION_JOBS, job).addOnCompleteListener(task -> {
            String jobKey = task.getResult().getId();

            transaction.setJobKey(jobKey);
            job.setKey(jobKey);

            updateJob(jobKey, job);
            updateTransaction(transaction.getKey(), transaction);
        });
    }

    public void addRider(final RiderItem rider) {
        addDataToCollection(COLLECTION_RIDERS, rider).addOnCompleteListener(task -> {
            String riderKey = task.getResult().getId();
            rider.setKey(riderKey);
            updateRider(riderKey, rider);
        });
    }

    public void addFarmer(final FarmerItem farmer) {
        addDataToCollection(COLLECTION_FARMERS, farmer).addOnCompleteListener(task -> {
            String farmerKey = task.getResult().getId();
            farmer.setKey(farmerKey);
            updateFarmer(farmerKey, farmer);
        });
    }

    public void addInventory(final InventoryItem inventoryItem) {
        addDataToCollection(COLLECTION_INVENTORY, inventoryItem).addOnCompleteListener(task -> {
            String inventoryItemKey = task.getResult().getId();
            inventoryItem.setKey(inventoryItemKey);
            updateInventory(inventoryItemKey, inventoryItem);
        });
    }

    //Merge Data
    private void updateManager(String managerKey, ManagerItem manager) {
        mergeDataToDocument(COLLECTION_MANAGERS, managerKey, manager);
    }

    public void updateTransaction(String transactionKey, TransactionItem transaction) {
        if (transactionKey != null) {
            mergeDataToDocument(COLLECTION_TRANSACTIONS, transactionKey, transaction);
            if (transaction.getJobKey() != null) {
                updateJob(transaction.getJobKey(), new JobItem(transaction));
            }
        }
    }

    public void updateJob(String jobKey, JobItem job) {
        mergeDataToDocument(COLLECTION_JOBS, jobKey, job);
    }

    public void updateRider(String riderKey, RiderItem rider) {
        mergeDataToDocument(COLLECTION_RIDERS, riderKey, rider);
    }

    public void updateFarmer(String farmerKey, FarmerItem farmer) {
        mergeDataToDocument(COLLECTION_FARMERS, farmerKey, farmer);
    }

    private void updateInventory(String inventoryKey, InventoryItem inventoryItem) {
        mergeDataToDocument(COLLECTION_INVENTORY, inventoryKey, inventoryItem);
    }

    //Get Data
    public void getPriceModel(final PriceModelQueryListener listener) {
        queryCollection(COLLECTION_PRICE_MODEL, "version", 0, (querySnapshot, e) -> {
            PriceModelItem priceModel = null;

            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    priceModel = snapshot.toObject(PriceModelItem.class);
                }
            }

            if (listener != null) {
                listener.onPriceModelQueryComplete(priceModel);
            }
        });
    }

    public void getManager(String managerKey, final ManagerQueryListener listener) {
        queryCollection(COLLECTION_MANAGERS, "key", managerKey, (querySnapshot, e) -> {
            ManagerItem manager = null;

            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    manager = snapshot.toObject(ManagerItem.class);
                    manager.setKey(snapshot.getId());
                }
            }

            listener.onManagerQueryComplete(manager);
        });
    }

    public void getTransaction(String transactionKey, final TransactionQueryListener listener) {
        queryCollection(COLLECTION_TRANSACTIONS, "key", transactionKey, (querySnapshot, e) -> {
            TransactionItem job = null;

            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    job = snapshot.toObject(TransactionItem.class);
                    job.setKey(snapshot.getId());
                }
            }

            listener.onTransactionQueryComplete(job);
        });
    }

    public void getJob(String jobKey, final JobQueryListener listener) {
        if (jobKey != null) {
            queryCollection(COLLECTION_JOBS, "key", jobKey, (querySnapshot, e) -> {
                JobItem job = null;

                if (querySnapshot != null) {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        job = snapshot.toObject(JobItem.class);
                        job.setKey(snapshot.getId());
                    }
                }

                listener.onJobQueryComplete(job);
            });
        }
    }

    public void getJobOnce(String jobKey, final JobQueryListener listener) {
        if (jobKey != null) {
            queryCollectionOnce(COLLECTION_JOBS, "key", jobKey, task -> {
                JobItem job = null;

                if (task.getResult() != null) {
                    List<DocumentSnapshot> documents = task.getResult().getDocuments();
                    for (DocumentSnapshot snapshot : documents) {
                        job = snapshot.toObject(JobItem.class);
                        job.setKey(snapshot.getId());
                    }
                }

                listener.onJobQueryComplete(job);
            });
        }
    }

    public void getTransactionOnce(String transactionKey, final TransactionQueryListener listener) {
        queryCollectionOnce(COLLECTION_TRANSACTIONS, "key", transactionKey, task -> {
            TransactionItem job = null;

            if (task.getResult() != null) {
                List<DocumentSnapshot> documents = task.getResult().getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    job = snapshot.toObject(TransactionItem.class);
                    job.setKey(snapshot.getId());
                }
            }

            listener.onTransactionQueryComplete(job);
        });
    }

    public void getRider(String riderKey, final RiderQueryListener listener) {
        queryCollection(COLLECTION_RIDERS, "key", riderKey, (querySnapshot, e) -> {
            RiderItem rider = null;

            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    rider = snapshot.toObject(RiderItem.class);
                    rider.setKey(snapshot.getId());
                }
            }

            listener.onRiderQueryComplete(rider);
        });
    }

    public void getFarmer(String farmerKey, final FarmerQueryListener listener) {
        queryCollection(COLLECTION_FARMERS, "key", farmerKey, (querySnapshot, e) -> {
            FarmerItem farmer = null;

            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    farmer = snapshot.toObject(FarmerItem.class);
                    farmer.setKey(snapshot.getId());
                }
            }

            listener.onFarmerQueryComplete(farmer);
        });
    }

    public void getInventoryItem(String inventoryItemKey, final InventoryItemQueryListener listener) {
        queryCollection(COLLECTION_INVENTORY, "key", inventoryItemKey, (querySnapshot, e) -> {
            InventoryItem inventoryItem = null;

            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    inventoryItem = snapshot.toObject(InventoryItem.class);
                    inventoryItem.setKey(snapshot.getId());
                }
            }

            listener.onInventoryItemQueryComplete(inventoryItem);
        });
    }

    public void getTransactions(final TransactionsQueryListener listener) {
        getCollection(COLLECTION_TRANSACTIONS, (querySnapshot, e) -> {
            ArrayList<TransactionItem> transactions = new ArrayList<>();
            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    TransactionItem job = snapshot.toObject(TransactionItem.class);
                    transactions.add(job);
                }
            }

            if (listener != null) {
                listener.onTransactionsQueryComplete(transactions);
            }
        });
    }

    public void getJobs(final JobsQueryListener listener) {
        getCollection(COLLECTION_JOBS, (querySnapshot, e) -> {
            ArrayList<JobItem> jobs = new ArrayList<>();
            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    JobItem job = snapshot.toObject(JobItem.class);
                    jobs.add(job);
                }
            }

            if (listener != null) {
                listener.onJobsQueryComplete(jobs);
            }
        });
    }

    public void getRiders(final RidersQueryListener listener) {
        getCollection(COLLECTION_RIDERS, (querySnapshot, e) -> {
            ArrayList<RiderItem> riders = new ArrayList<>();
            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    RiderItem rider = snapshot.toObject(RiderItem.class);
                    riders.add(rider);
                }
            }

            if (listener != null) {
                listener.onRidersQueryComplete(riders);
            }
        });
    }

    public void getFarmers(final FarmersQueryListener listener) {
        getCollection(COLLECTION_FARMERS, (querySnapshot, e) -> {
            ArrayList<FarmerItem> farmers = new ArrayList<>();
            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    FarmerItem farmer = snapshot.toObject(FarmerItem.class);
                    farmers.add(farmer);
                }
            }

            if (listener != null) {
                listener.onFarmersQueryComplete(farmers);
            }
        });
    }

    public void getInventory(final InventoryQueryListener listener) {
        getCollection(COLLECTION_INVENTORY, (querySnapshot, e) -> {
            ArrayList<InventoryItem> inventory = new ArrayList<>();
            if (querySnapshot != null) {
                List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    InventoryItem inventoryItem = snapshot.toObject(InventoryItem.class);
                    inventory.add(inventoryItem);
                }
            }
            if (listener != null) {
                listener.onInventoryQueryComplete(inventory);
            }
        });
    }

    //Query Data
    public void getRiderByBarCode(String barcode, final RiderQueryListener listener) {
        queryCollection(COLLECTION_RIDERS, "barcode", barcode, (queryDocumentSnapshots, e) -> {
            RiderItem rider = null;

            if (queryDocumentSnapshots != null) {
                List<DocumentSnapshot> documents = queryDocumentSnapshots.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    rider = snapshot.toObject(RiderItem.class);
                    rider.setKey(snapshot.getId());
                }
            }

            listener.onRiderQueryComplete(rider);
        });
    }

    public void getFarmerByBarCodeOnce(String barcode, final FarmerQueryListener listener) {
        queryCollectionOnce(COLLECTION_FARMERS, "farmerBarCode", barcode, task -> {
            FarmerItem farmer = null;

            if (task.getResult() != null) {
                List<DocumentSnapshot> documents = task.getResult().getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    farmer = snapshot.toObject(FarmerItem.class);
                    farmer.setKey(snapshot.getId());
                }
            }

            listener.onFarmerQueryComplete(farmer);
        });
    }

    public void getJobsByRider(String riderKey, final JobsQueryListener listener) {
        queryCollection(COLLECTION_JOBS, "riderKey", riderKey, (queryDocumentSnapshots, e) -> {
            ArrayList<JobItem> jobs = new ArrayList<>();
            if (queryDocumentSnapshots != null) {
                List<DocumentSnapshot> documents = queryDocumentSnapshots.getDocuments();
                for (DocumentSnapshot snapshot : documents) {
                    JobItem job = snapshot.toObject(JobItem.class);
                    jobs.add(job);
                }
            }

            listener.onJobsQueryComplete(jobs);
        });
    }
}