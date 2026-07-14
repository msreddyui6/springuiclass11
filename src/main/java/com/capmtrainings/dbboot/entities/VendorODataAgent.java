package com.capmtrainings.dbboot.entities;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.olingo.odata2.api.edm.EdmEntitySet;
import org.springframework.beans.factory.annotation.Autowired;

import com.capmtrainings.dbboot.processor.ODataInterface;
import com.capmtrainings.dbboot.service.IVendorPersistence;

public class VendorODataAgent implements ODataInterface {
    @Autowired
    IVendorPersistence vendorDB;

    @Override
    public List<?> getEntitySet() {
        return vendorDB.findAll();

        // TODO Auto-generated method stub
       // throw new UnsupportedOperationException(
          //      "Unimplemented method 'getEntitySet'");
    }

    @Override
    public Object getEntity(Map<String, ?> keys) {

        // TODO Auto-generated method stub
        if (keys == null || keys.isEmpty()) {
            return null;
        }

        Object id = null;
        if (keys.containsKey("Id")) {
            id = keys.get("Id");
        } else if (keys.containsKey("id")) {
            id = keys.get("id");
        } else if (keys.containsKey("code")) {
            id = keys.get("code");
        } else if (keys.containsKey("Code")) {
            id = keys.get("Code");
        } else {
            id = keys.values().iterator().next();
        }

        if (id == null) {
            return null;
        }

        return vendorDB.findById(String.valueOf(id)).orElse(null);
        //throw new UnsupportedOperationException(
          //      "Unimplemented method 'getEntity'");
    }

 @Override
public List<?> getRelatedEntity(
        Object source,
        String relatedEntityName,
        Map<String, Object> keys,
        Field sourceField) {

    // TODO Auto-generated method stub
    Vendor p;

    try {

        p = (Vendor) source;

    } catch (Exception e) {

        // TODO: handle exception
        Map<String, String> targetKey =
                (Map<String, String>) source;

        String vendorId = targetKey.get("Id");

        p = vendorDB.findById(vendorId).get();
    }

    if (relatedEntityName.equalsIgnoreCase("AddressSet")) {

        return p.getAddresses();
    }

    return new ArrayList<>();
}

    @Override
    public void createEntity(Object dataToCreate) {

        // TODO Auto-generated method stub
        vendorDB.save((Vendor) dataToCreate);
        //throw new UnsupportedOperationException(
          //      "Unimplemented method 'createEntity'");
    }

    @Override
    public void deleteEntity(Map<String, ?> keys) {

        // TODO Auto-generated method stub
        if (keys == null || keys.isEmpty()) {
            return;
        }

        Object id = keys.containsKey("Id") ? keys.get("Id") :
                (keys.containsKey("id") ? keys.get("id") :
                        (keys.containsKey("code") ? keys.get("code") :
                                keys.values().iterator().next()));

        if (id == null) {
            return;
        }

        vendorDB.deleteById(String.valueOf(id));
        //throw new UnsupportedOperationException(
           //     "Unimplemented method 'deleteEntity'");
    }

    @Override
    public void updateEntity(Object dataToUpdate) {

        // TODO Auto-generated method stub
        vendorDB.save((Vendor) dataToUpdate);
        //throw new UnsupportedOperationException(
           //     "Unimplemented method 'updateEntity'");
    }

    @Override
    public void writeRelation(
            EdmEntitySet sourceEntitySet,
            Object sourceData,
            EdmEntitySet targetEntitySet,
            Map<String, Object> targetKeys) {

        // TODO Auto-generated method stub
        throw new UnsupportedOperationException(
                "Unimplemented method 'writeRelation'");
    }

}