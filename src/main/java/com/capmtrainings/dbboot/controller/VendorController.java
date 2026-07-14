package com.capmtrainings.dbboot.controller;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.capmtrainings.dbboot.service.VendorService;
import com.capmtrainings.dbboot.entities.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;





@RestController

public class VendorController {

    @Autowired
    public VendorService myVendorSrv;

    @RequestMapping("/vendors")
    public List<Vendor> getAllVendors() {
        return myVendorSrv.getAllVendors();
    }

    @PostMapping("/vendor/seed")
    public List<Vendor> seedVendors() {
        List<Vendor> created = new java.util.ArrayList<>();

        System.out.println("[VendorController] seeding vendors via /vendor/seed");

        for (int i = 1; i <= 10; i++) {
            Vendor v = new Vendor();
            v.setCode(null);
            v.setCompanyName("Seed Company " + i);
            v.setContactPerson("Seed Contact " + i);
            v.setFirstName("SeedFirst" + i);
            v.setLastName("SeedLast" + i);
            v.setWebsite("seed" + i + ".example.com");
            v.setEmail("seed" + i + "@example.com");
            v.setStatus(1);

            Vendor saved = myVendorSrv.createVendor(v);
            System.out.println("[VendorController] saved vendor id=" + saved.getCode());
            created.add(saved);
        }

        return created;
    }

    @PostMapping("/vendor")
    public Vendor createVendor(@RequestBody Vendor myVendor) {
        System.out.println("Received vendor: " + myVendor);
        Vendor entity = myVendorSrv.createVendor(myVendor);
        //TODO: process POST request
        
        return entity;
    }
    
   //Exersise: implement byId update and delete operations for vendor entity

  @GetMapping("/vendor/{id}")
  public Vendor getVendorByID(@PathVariable String id) {
      return myVendorSrv.readVendorByID(id).orElse(null);
  }
  
   @PutMapping("vendor/{id}")
   public Vendor updateVendor(@PathVariable String id, @RequestBody Vendor vendorData) {
       //TODO: process PUT request
       
       return myVendorSrv.updateVendorByID(id, vendorData);
   }
    @DeleteMapping("/vendor/{id}")
    public void deleteVendor(@PathVariable String id) {
        myVendorSrv.deleteVendorByID(id);
    }
    // http://localhost:8080/vendor/search?companyName=TCS
   @RequestMapping("/vendor/search")
   public List<Vendor> searchByCompanyString(@RequestParam String companyName) {
       return myVendorSrv.getVendorByCompanyName(companyName);
   }
// http://localhost:8080/vendor/lookup/sap
   @RequestMapping("/vendor/lookup/{email}")
   public List<Vendor> lookupVendorByEmail(@PathVariable String email) {
       return myVendorSrv.getVendorByEmail(email);
   }

}
