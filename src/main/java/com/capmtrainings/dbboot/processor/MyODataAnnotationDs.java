package com.capmtrainings.dbboot.processor;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.metamodel.EntityType;

import org.apache.olingo.odata2.annotation.processor.core.datasource.DataStore;
import org.apache.olingo.odata2.annotation.processor.core.datasource.DataSource;
import org.apache.olingo.odata2.annotation.processor.core.util.AnnotationHelper;
import org.apache.olingo.odata2.annotation.processor.core.util.AnnotationRuntimeException;
import org.apache.olingo.odata2.annotation.processor.core.util.ClassHelper;
import org.apache.olingo.odata2.annotation.processor.core.util.AnnotationHelper.AnnotatedNavInfo;
import org.apache.olingo.odata2.api.annotation.edm.EdmEntityType;

import org.apache.olingo.odata2.api.edm.EdmEntitySet;
import org.apache.olingo.odata2.api.edm.EdmException;
import org.apache.olingo.odata2.api.edm.EdmFunctionImport;

import org.apache.olingo.odata2.api.exception.ODataApplicationException;
import org.apache.olingo.odata2.api.exception.ODataException;
import org.apache.olingo.odata2.api.exception.ODataNotFoundException;
import org.apache.olingo.odata2.api.exception.ODataNotImplementedException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MyODataAnnotationDs implements MyODataSource {

    private static final AnnotationHelper ANNOTATION_HELPER =
            new AnnotationHelper();

    private final Map<String, DataStore<Object>> dataStores =
            new HashMap<>();

    @Autowired
    private ApplicationContext appContext;

    private final Map<String, Object> oDataAgents =
            new HashMap<>();

    public void setAppContext(ApplicationContext appContext) {
        this.appContext = appContext;
    }

    public MyODataAnnotationDs(final String packageToScan)
            throws ODataException {

        this(packageToScan, true);
    }

    public MyODataAnnotationDs(
            final String packageToScan,
            final boolean persistInMemory)
            throws ODataException {

        List<Class<?>> foundClasses =
        ClassHelper.loadClasses(
                packageToScan,
                new ClassHelper.ClassValidator() {

                    @Override
                    public boolean isClassValid(
                            final Class<?> c) {

                        return c.getAnnotation(EdmEntityType.class) != null;
                    }
                });

        this.init(foundClasses);
    }

    @SuppressWarnings("unchecked")
    private void init(
            final Collection<Class<?>> annotatedClasses)
            throws ODataException {

        try {

            for (Class<?> clz : annotatedClasses) {

                String entitySetName =
                        ANNOTATION_HELPER.extractEntitySetName(clz);

                if (entitySetName != null) {

                    DataStore<Object> dhs =
                            (DataStore<Object>) DataStore.createInMemory(clz);

                    dataStores.put(entitySetName, dhs);

                } else if (!ANNOTATION_HELPER.isEdmAnnotated(clz)) {

                    throw new ODataException(
                            "Found non-annotated class during DataStore initialization: "
                                    + clz.getName());
                }
            }

        } catch (DataStore.DataStoreException e) {

            throw new ODataException(
                    "Error during DataStore initialization: "
                            + e.getMessage(),
                    e);
        }
    }

    private String getEntitySetBeanFullClassName(
            EdmEntitySet entitySet)
            throws EdmException {

        return this.getEntitySetBeanClass(entitySet)
                .getName();
    }

    private Class<?> getEntitySetBeanClass(
            EdmEntitySet entitySet)
            throws EdmException {

        DataStore<Object> ds = dataStores.get(entitySet.getName());

        if (ds == null) {
            throw new EdmException(
                    EdmException.COMMON,
                    "No DataStore found for entity set: "
                            + entitySet.getName());
        }

        return ds.getDataTypeClass();
    }

    private String getODataBeanAgentName(
            EdmEntitySet entitySet)
            throws EdmException {

        // The Spring beans are registered with the entity class
        // fully-qualified name plus the 'ODataAgent' suffix
        // (e.g. com.capmtrainings.dbboot.entities.VendorODataAgent).
        // Build the expected bean name accordingly.
        return this.getEntitySetBeanFullClassName(entitySet)
                + "ODataAgent";
    }

    private ODataInterface getODataInterfaceByName(
            String beanName) {

        Object oDataInterface = oDataAgents.get(beanName);

        if (oDataInterface == null) {

            try {

                oDataInterface = appContext.getBean(beanName);

                oDataAgents.put(beanName, oDataInterface);

            } catch (Exception e) {

                log.error("Failed to get bean {}", beanName, e);

                throw new IllegalStateException(
                        "Bean not found: " + beanName,
                        e);
            }
        }

        return (ODataInterface) oDataInterface;
    }

    @Override
    public List<?> readData(
            EdmEntitySet entitySet)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {

        ODataInterface oDataInterface =
                this.getODataInterfaceByName(
                        this.getODataBeanAgentName(entitySet));

        return oDataInterface.getEntitySet();
    }

    @Override
    public Object readData(
            EdmEntitySet entitySet,
            Map<String, Object> keys)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {

        ODataInterface oDataInterface =
                this.getODataInterfaceByName(
                        this.getODataBeanAgentName(entitySet));

        return oDataInterface.getEntity(keys);
    }

    @Override
    public Object readData(
            EdmFunctionImport function,
            Map<String, Object> parameters,
            Map<String, Object> keys)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {

        return null;
    }

    @Override
    public Object readRelatedData(
            EdmEntitySet sourceEntitySet,
            Object sourceData,
            EdmEntitySet targetEntitySet,
            Map<String, Object> targetKeys)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {

        DataStore<?> sourceStore =
                dataStores.get(sourceEntitySet.getName());

        DataStore<?> targetStore =
                dataStores.get(targetEntitySet.getName());

        AnnotatedNavInfo navInfo =
                ANNOTATION_HELPER.getCommonNavigationInfo(
                        sourceStore.getDataTypeClass(),
                        targetStore.getDataTypeClass());

        try {

            Field sourceField = navInfo.getFromField();

            sourceField.setAccessible(true);

            return sourceField.get(sourceData);

        } catch (Exception e) {

            throw new AnnotationRuntimeException(e);
        }
    }

    @Override
    public Object newDataObject(
            EdmEntitySet entitySet)
            throws ODataNotImplementedException,
            EdmException,
            ODataApplicationException {

        DataStore<Object> ds =
                dataStores.get(entitySet.getName());

        if (ds == null) {
            throw new ODataApplicationException(
                    "No DataStore found for entity set: " + entitySet.getName(),
                    java.util.Locale.ENGLISH);
        }

        try {

            return ds.getDataTypeClass()
                    .getDeclaredConstructor()
                    .newInstance();

        } catch (Exception e) {
            log.error("Instantiation error", e);
            throw new ODataApplicationException(
                    "Error instantiating data object: " + e.getMessage(),
                    java.util.Locale.ENGLISH);
        }
    }

    @Override
    public void writeBinaryData(
            EdmEntitySet entitySet,
            Object mediaLinkEntryData,
            byte[] binaryData)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {
        // Not implemented - can be extended if needed
    }

    public void writeBinaryData(
            EdmEntitySet entitySet,
            Object mediaLinkEntryData,
            DataSource.BinaryData binaryData)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {
        // Not implemented - can be extended if needed
    }

    @Override
    public DataSource.BinaryData readBinaryData(
            EdmEntitySet entitySet,
            Object mediaLinkEntryData)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {
        // Not implemented - can be extended if needed
        return null;
    }

    @Override
    public void deleteData(
            EdmEntitySet entitySet,
            Map<String, Object> keys)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {

        ODataInterface oDataInterface =
                this.getODataInterfaceByName(
                        this.getODataBeanAgentName(entitySet));

        oDataInterface.deleteEntity(keys);
    }

    @Override
    public void writeRelation(
            EdmEntitySet sourceEntitySet,
            Object sourceData,
            EdmEntitySet targetEntitySet,
            Map<String, Object> targetKeys)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {

        ODataInterface oDataInterface =
                this.getODataInterfaceByName(
                        this.getODataBeanAgentName(targetEntitySet));

        oDataInterface.writeRelation(
                sourceEntitySet,
                sourceData,
                targetEntitySet,
                targetKeys);
    }

   
    public void updateData(
            EdmEntitySet entitySet,
            Object data)
            throws ODataNotImplementedException,
            EdmException,
            ODataApplicationException {

        ODataInterface oDataInterface =
                this.getODataInterfaceByName(
                        this.getODataBeanAgentName(entitySet));

        oDataInterface.updateEntity(data);
    }

    @Override
    public void deleteRelation(
            EdmEntitySet sourceEntitySet,
            Object sourceData,
            EdmEntitySet targetEntitySet,
            Map<String, Object> targetKeys)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException {
        // Not implemented - can be extended if needed
    }

    @Override
    public void createData(
            EdmEntitySet entitySet,
            Object data)
            throws ODataNotImplementedException,
            EdmException,
            ODataApplicationException {
        
        ODataInterface oDataInterface =
                this.getODataInterfaceByName(
                        this.getODataBeanAgentName(entitySet));

        oDataInterface.createEntity(data);
    }
}