sap.ui.define([
    "sap/ui/core/mvc/Controller",
    "sap/m/MessageToast",
    "sap/ui/model/json/JSONModel",
    "sap/m/MessageBox"
], function (Controller, MessageToast, JSONModel, MessageBox) {
    "use strict";

    return Controller.extend("donald.controller.Main", {
         // Class constructor
        onInit: function () {
            var oModel = new JSONModel();
            oModel.loadData("/anubhav.svc/VendorSet?$format=json");
            sap.ui.getCore().setModel(oModel);
            var oModel = new JSONModel({
                data:{
code: "",
companyName: "IBM",
contactPerson: "",
firstName: "",
lastName: "",
website: "",
email: "",
status: 1,
regDate: new Date()
                }
            });
            // set it as local model to be used in the view
            sap.ui.getCore().setModel(oModel, "local");
        },

        onLoadData: function () {
            MessageToast.show("Load Data button clicked");
        },
        onCreateData: function () {
            var oModel = sap.ui.getCore().getModel("local");
            var oData = oModel.getProperty("/data");

            // POST to compatibility endpoint that accepts OData-style JSON
            var payload = oData;

            jQuery.ajax({
                url: "/anubhav.svc/VendorSet",
                method: "POST",
                contentType: "application/json",
                data: JSON.stringify(payload),
                success: function (result) {
                    MessageToast.show("Data created successfully");
                    // reload main JSON model
                    var mainModel = sap.ui.getCore().getModel();
                    if (mainModel && mainModel.loadData) {
                        mainModel.loadData("/anubhav.svc/VendorSet?$format=json");
                    }
                },
                error: function (xhr, status, error) {
                    MessageBox.error("Error while creating data: " + error);
                }
            });
        }

    });
});