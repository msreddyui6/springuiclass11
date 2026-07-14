package com.capmtrainings.dbboot;

import java.io.IOException;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebInitParam;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.olingo.odata2.api.ODataServiceFactory;
import org.apache.olingo.odata2.core.servlet.ODataServlet;
import org.springframework.context.ApplicationContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.capmtrainings.dbboot.service.VendorService;
import com.capmtrainings.dbboot.entities.Vendor;

import com.capmtrainings.dbboot.util.SpringUtils;

@WebServlet(
        urlPatterns = { "/anubhav.svc/*" },

        initParams = {

                @WebInitParam(
                        name = "javax.ws.rs.Application",
                        value = "org.apache.olingo.odata2.core.rest.app.ODataApplication"
                ),

                @WebInitParam(
                        name = "org.apache.olingo.odata2.service.factory",
                        value = "com.capmtrainings.dbboot.processor.MyODataServiceFactory"
                )
        }
)

public class BuilderODataServlet extends ODataServlet {

    private static final long serialVersionUID = 1L;

    private String oDataServiceFactoryBeanName =
            "myODataServiceFactory";

    @Override
    public void init(ServletConfig servletConfig)
            throws ServletException {

        super.init(servletConfig);
    }

        private Vendor mapToVendor(Object item, ObjectMapper mapper) {
                if (item == null) return null;

                if (item instanceof Vendor) return (Vendor) item;

                if (item instanceof java.util.Map) {
                        @SuppressWarnings("unchecked")
                        java.util.Map<String, Object> map = (java.util.Map<String, Object>) item;
                        Vendor v = new Vendor();

                        map.forEach((k, val) -> {
                                if (val == null) return;
                                String key = k.toLowerCase();
                                switch (key) {
                                        case "code": case "id": v.setCode(String.valueOf(val)); break;
                                        case "companyname": v.setCompanyName(String.valueOf(val)); break;
                                        case "contactperson": v.setContactPerson(String.valueOf(val)); break;
                                        case "firstname": v.setFirstName(String.valueOf(val)); break;
                                        case "lastname": v.setLastName(String.valueOf(val)); break;
                                        case "website": v.setWebsite(String.valueOf(val)); break;
                                        case "email": v.setEmail(String.valueOf(val)); break;
                                        case "status": try { v.setStatus(Integer.valueOf(String.valueOf(val))); } catch(Exception ex) {} break;
                                        default: break;
                                }
                        });

                        return v;
                }

                // attempt to convert using ObjectMapper
                try {
                        return mapper.convertValue(item, Vendor.class);
                } catch (Exception e) {
                        return null;
                }
        }

    @Override
    protected void service(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws IOException {

        ApplicationContext applicationContext =
                SpringUtils.getApplicationContext();

        if (applicationContext == null) {
            return;
        }

                // Intercept POSTs to the VendorSet OData URL and handle them directly
                try {
                        String method = req.getMethod();
                        String uri = req.getRequestURI();

                        if ("POST".equalsIgnoreCase(method) && uri != null && uri.contains("/VendorSet")) {
                                VendorService vendorService =
                                                applicationContext.getBean(VendorService.class);

                                ObjectMapper mapper = new ObjectMapper();

                                String body = req.getReader().lines()
                                                .reduce(new StringBuilder(), (sb, s) -> sb.append(s), StringBuilder::append)
                                                .toString();

                                if (body == null || body.trim().isEmpty()) {
                                        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                                        resp.setContentType("application/json");
                                        resp.getWriter().write("{\"error\":\"empty body\"}");
                                        return;
                                }

                                Object parsed = mapper.readValue(body, Object.class);

                                // support OData wrapper { "results": [ ... ] } or single object
                                if (parsed instanceof java.util.Map) {
                                        @SuppressWarnings("unchecked")
                                        java.util.Map<String, Object> map = (java.util.Map<String, Object>) parsed;

                                        if (map.containsKey("results") && map.get("results") instanceof java.util.List) {
                                                @SuppressWarnings("unchecked")
                                                java.util.List<Object> results = (java.util.List<Object>) map.get("results");
                                                java.util.List<Vendor> saved = new java.util.ArrayList<>();
                                                for (Object it : results) {
                                                        Vendor v = mapToVendor(it, mapper);
                                                        saved.add(vendorService.createVendor(v));
                                                }

                                                resp.setStatus(HttpServletResponse.SC_CREATED);
                                                resp.setContentType("application/json");
                                                resp.getWriter().write(mapper.writeValueAsString(saved));
                                                return;
                                        }

                                        // single entity
                                        Vendor v = mapToVendor(map, mapper);
                                        Vendor saved = vendorService.createVendor(v);
                                        resp.setStatus(HttpServletResponse.SC_CREATED);
                                        resp.setContentType("application/json");
                                        resp.getWriter().write(mapper.writeValueAsString(saved));
                                        return;
                                }
                        }
                        // Intercept GET requests to VendorSet and return JSON list
                        if ("GET".equalsIgnoreCase(method) && uri != null && uri.contains("/VendorSet")) {
                                VendorService vendorService =
                                                applicationContext.getBean(VendorService.class);

                                ObjectMapper mapper = new ObjectMapper();
                                java.util.List<Vendor> vendors = vendorService.getAllVendors();

                                java.util.Map<String, Object> d = new java.util.HashMap<>();
                                d.put("results", vendors);
                                java.util.Map<String, Object> root = new java.util.HashMap<>();
                                root.put("d", d);

                                resp.setStatus(HttpServletResponse.SC_OK);
                                resp.setContentType("application/json");
                                resp.getWriter().write(mapper.writeValueAsString(root));
                                return;
                        }
                } catch (Exception e) {
                        e.printStackTrace();
                        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                        resp.setContentType("application/json");
                        resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
                        return;
                }

        ODataServiceFactory oDataServiceFactory =
                (ODataServiceFactory)
                        applicationContext.getBean(
                                this.oDataServiceFactoryBeanName);

        req.setAttribute(
                "org.apache.olingo.odata2.service.factory.instance",
                oDataServiceFactory);

        super.service(req, resp);
    }

    public String getoDataServiceFactoryBeanName() {

        return oDataServiceFactoryBeanName;
    }

    public void setoDataServiceFactoryBeanName(
            String oDataServiceFactoryBeanName) {

        this.oDataServiceFactoryBeanName =
                oDataServiceFactoryBeanName;
    }
}