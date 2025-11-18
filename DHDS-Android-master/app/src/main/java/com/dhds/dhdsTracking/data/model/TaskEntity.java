package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "task")
public class TaskEntity {
    @PrimaryKey
    private int id;
    @Ignore
    public TaskEntity() {
    }
    public boolean showProductModal;

    public boolean isShowMachinePartsAndConsumableModal() {
        return showMachinePartsAndConsumableModal;
    }

    public void setShowMachinePartsAndConsumableModal(boolean showMachinePartsAndConsumableModal) {
        this.showMachinePartsAndConsumableModal = showMachinePartsAndConsumableModal;
    }

    public boolean showMachinePartsAndConsumableModal;
    private String name;
    private String description;
    public boolean IsReceivingShipment;
    public boolean IsDeliveringShipment;
    public boolean ShowInvoiceIdModal;
    public boolean AutoStop;
    public boolean ShowMachinePartsModal;
    public boolean EnableDescription;

    public boolean isEnableDescription() {
        return EnableDescription;
    }

    public void setEnableDescription(boolean enableDescription) {
        EnableDescription = enableDescription;
    }

    public boolean isShowMachinePartsModal() {
        return ShowMachinePartsModal;
    }

    public void setShowMachinePartsModal(boolean showMachinePartsModal) {
        ShowMachinePartsModal = showMachinePartsModal;
    }

    public boolean isShowConsumablesModal() {
        return ShowConsumablesModal;
    }

    public void setShowConsumablesModal(boolean showConsumablesModal) {
        ShowConsumablesModal = showConsumablesModal;
    }

    public boolean ShowConsumablesModal;

    public boolean isAutoStop() {
        return AutoStop;
    }

    public void setAutoStop(boolean autoStop) {
        AutoStop = autoStop;
    }

    public boolean isShowInvoiceIdModal() {
        return ShowInvoiceIdModal;
    }

    public void setShowInvoiceIdModal(boolean showInvoiceIdModal) {
        ShowInvoiceIdModal = showInvoiceIdModal;
    }

    public boolean isReceivingShipment() {
        return IsReceivingShipment;
    }

    public void setReceivingShipment(boolean receivingShipment) {
        IsReceivingShipment = receivingShipment;
    }

    public boolean isDeliveringShipment() {
        return IsDeliveringShipment;
    }

    public void setDeliveringShipment(boolean deliveringShipment) {
        IsDeliveringShipment = deliveringShipment;
    }

    public boolean isOnGoing() {
        return onGoing;
    }

    public void setOnGoing(boolean onGoing) {
        this.onGoing = onGoing;
    }

    private boolean onGoing;

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isShowProductModal() {
        return showProductModal;
    }

    public void setShowProductModal(boolean showProductModal) {
        this.showProductModal = showProductModal;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TaskEntity(int id,  String name) {
        this.id = id;
        this.name = name;
    }
}