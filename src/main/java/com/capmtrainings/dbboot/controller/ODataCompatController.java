package com.capmtrainings.dbboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.capmtrainings.dbboot.entities.Vendor;
import com.capmtrainings.dbboot.service.VendorService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class ODataCompatController {

    @Autowired
    VendorService vendorService;

    // Accept OData-style POSTs to /anubhav.svc/VendorSet
    @PostMapping(path = "/anubhav.svc/VendorSet", consumes = "application/json", produces = "application/json")
    public Object createVendors(@RequestBody Object body) {

        // The OData client may send a single entity or an OData wrapper; try to handle both.
        List<Vendor> created = new ArrayList<>();

        try {
            if (body instanceof java.util.Map) {
                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> map = (java.util.Map<String, Object>) body;

                // If the payload contains 'd' or 'results', extract the inner object
                if (map.containsKey("d")) {
                    Object d = map.get("d");
                    if (d instanceof java.util.Map) {
                        map = (java.util.Map<String, Object>) d;
                    }
                }

                // If it's an OData feed wrapper
                if (map.containsKey("results") && map.get("results") instanceof java.util.List) {
                    @SuppressWarnings("unchecked")
                    java.util.List<Object> results = (java.util.List<Object>) map.get("results");
                    for (Object item : results) {
                        Vendor v = mapToVendor(item);
                        created.add(vendorService.createVendor(v));
                    }
                    return created;
                }

                // Otherwise single entity
                Vendor v = mapToVendor(map);
                Vendor saved = vendorService.createVendor(v);
                return saved;
            }

            // Fallback: try to convert using Jackson via Vendor class
            Vendor v = vendorService.createVendor((Vendor) body);
            return v;

        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.singletonMap("error", e.getMessage());
        }
    }

    // Provide OData-style GET for /anubhav.svc/VendorSet
    @GetMapping(path = "/anubhav.svc/VendorSet", produces = "application/json")
    public Object getVendorSet() {
        List<Vendor> vendors = vendorService.getAllVendors();
        Map<String, Object> d = new HashMap<>();
        d.put("results", vendors);
        Map<String, Object> root = new HashMap<>();
        root.put("d", d);
        return root;
    }

    private Vendor mapToVendor(Object item) {
        if (item == null) {
            return null;
        }

        if (item instanceof Vendor) {
            return (Vendor) item;
        }

        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> map = (java.util.Map<String, Object>) item;

        Vendor v = new Vendor();

        // Map common JSON property names (case-insensitive)
        map.forEach((k, val) -> {
            if (val == null) return;
            String key = k.toLowerCase();
            switch (key) {
                case "cod" :
                case "code":
                case "id":
                    v.setCode(String.valueOf(val));
                    break;
                case "companyname":
                    v.setCompanyName(String.valueOf(val));
                    break;
                case "contactperson":
                    v.setContactPerson(String.valueOf(val));
                    break;
                case "firstname":
                    v.setFirstName(String.valueOf(val));
                    break;
                case "lastname":
                    v.setLastName(String.valueOf(val));
                    break;
                case "website":
                    v.setWebsite(String.valueOf(val));
                    break;
                case "email":
                    v.setEmail(String.valueOf(val));
                    break;
                case "status":
                    try { v.setStatus(Integer.valueOf(String.valueOf(val))); } catch(Exception ex) {}
                    break;
                case "regdate":
                    try { /* ignore or parse if needed */ } catch(Exception ex) {}
                    break;
                default:
                    break;
            }
        });

        return v;
    }

}
