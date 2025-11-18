package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "activities")
public class ActivityEntity {

    @PrimaryKey(autoGenerate = true)
    private int androidId;
    //serverId is the primary key for the server
    private int serverId =-1;
    private int machineId = -1;
    private int workerId = -1;
    private int clientId = -1;
    private int taskId = -1;
    private int productId = -1;
    private double countOfProduct = -1;
    private String machineName;
    private String workerName;
    private String clientName;
    private String taskName;
    private String productName;
    private boolean isCustomTask = false;
    private Date startDateTime = null;
    private Date endDateTime = null;
    private String invoiceId;
    private String customDescription ="";
    public ActivityStatus activityStatus = ActivityStatus.NotStartedInServer;

    public ActivityEntity() {
    }

    public String getCustomDescription() {
        return customDescription;
    }

    public void setCustomDescription(String customDescription) {
        this.customDescription = customDescription;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public String getWorkerName() {
        return workerName;
    }

    public void setWorkerName(String workerName) {
        this.workerName = workerName;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getAndroidId() {
        return androidId;
    }

    public void setAndroidId(int androidId) {
        this.androidId = androidId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getMachineId() {
        return machineId;
    }

    public void setMachineId(int machineId) {
        this.machineId = machineId;
    }

    public int getWorkerId() {
        return workerId;
    }

    public void setWorkerId(int workerId) {
        this.workerId = workerId;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public boolean isCustomTask() {
        return isCustomTask;
    }

    public void setCustomTask(boolean customTask) {
        isCustomTask = customTask;
    }

    public Date getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(Date startDateTime) {
        this.startDateTime = startDateTime;
    }

    public Date getEndDateTime() {
        return endDateTime;
    }

    public void setEndDateTime(Date endDateTime) {
        this.endDateTime = endDateTime;
    }

    public ActivityStatus getActivityStatus() {
        return activityStatus;
    }

    public void setActivityStatus(ActivityStatus activityStatus) {
        this.activityStatus = activityStatus;
    }

    public double getCountOfProduct() {
        return countOfProduct;
    }

    public void setCountOfProduct(double countOfProduct) {
        this.countOfProduct = countOfProduct;
    }

    public ActivityEntity(int androidId, int serverId, int machineId, int workerId, int clientId, int taskId, int productId, boolean isCustomTask, Date startDateTime, Date endDateTime, ActivityStatus activityStatus) {
        this.androidId = androidId;
        this.serverId = serverId;
        this.machineId = machineId;
        this.workerId = workerId;
        this.clientId = clientId;
        this.taskId = taskId;
        this.productId = productId;
        this.isCustomTask = isCustomTask;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.activityStatus = activityStatus;
    }

    public enum ActivityStatus{
        NotStartedInServer(0),
        StartedInServer(1),
        StoppedInServer(2);
        private int value;
        ActivityStatus(int value){
            this.value = value;
        }
        public int getValue(){
            return value;
        }
    }
}
