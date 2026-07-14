package com.capmtrainings.dbboot.processor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.olingo.odata2.annotation.processor.core.DataSourceProcessor;
import org.apache.olingo.odata2.annotation.processor.core.datasource.AnnotationValueAccess;
import org.apache.olingo.odata2.annotation.processor.core.datasource.DataSource;

import org.apache.olingo.odata2.api.ODataCallback;
import org.apache.olingo.odata2.api.edm.EdmEntitySet;
import org.apache.olingo.odata2.api.edm.EdmEntityType;
import org.apache.olingo.odata2.api.edm.EdmException;
import org.apache.olingo.odata2.api.edm.EdmFunctionImport;
import org.apache.olingo.odata2.api.edm.EdmProperty;
import org.apache.olingo.odata2.api.edm.EdmSimpleType;
import org.apache.olingo.odata2.api.edm.EdmSimpleTypeException;
import org.apache.olingo.odata2.api.edm.EdmStructuralType;
import org.apache.olingo.odata2.api.edm.EdmType;
import org.apache.olingo.odata2.api.ep.EntityProvider;
import org.apache.olingo.odata2.api.ep.EntityProviderWriteProperties;
import org.apache.olingo.odata2.api.ep.callback.OnWriteEntryContent;
import org.apache.olingo.odata2.api.ep.callback.OnWriteFeedContent;
import org.apache.olingo.odata2.api.ep.callback.WriteEntryCallbackContext;
import org.apache.olingo.odata2.api.ep.callback.WriteEntryCallbackResult;
import org.apache.olingo.odata2.api.ep.callback.WriteFeedCallbackContext;
import org.apache.olingo.odata2.api.ep.callback.WriteFeedCallbackResult;
import org.apache.olingo.odata2.api.exception.ODataApplicationException;
import org.apache.olingo.odata2.api.exception.ODataException;
import org.apache.olingo.odata2.api.exception.ODataHttpException;
import org.apache.olingo.odata2.api.exception.ODataNotFoundException;
import org.apache.olingo.odata2.api.processor.ODataContext;
import org.apache.olingo.odata2.api.processor.ODataResponse;
import org.apache.olingo.odata2.api.uri.ExpandSelectTreeNode;
import org.apache.olingo.odata2.api.uri.KeyPredicate;
import org.apache.olingo.odata2.api.uri.NavigationSegment;
import org.apache.olingo.odata2.api.uri.UriParser;
import org.apache.olingo.odata2.api.uri.info.GetEntitySetCountUriInfo;
import org.apache.olingo.odata2.api.uri.info.GetEntitySetUriInfo;
import org.apache.olingo.odata2.api.uri.info.GetEntityUriInfo;
import org.apache.olingo.odata2.api.uri.info.GetFunctionImportUriInfo;

public class MyODataProcessor extends DataSourceProcessor {

    public MyODataProcessor(final DataSource dataSource, final AnnotationValueAccess valueAccess) {
        super(dataSource, valueAccess);
    }

    @Override
    public ODataResponse readEntitySet(final GetEntitySetUriInfo uriInfo, final String contentType)
            throws ODataException {

        final List<Object> data = new ArrayList<Object>();

        try {
            @SuppressWarnings("unchecked")
            final List<?> retrieved = (List<?>) retrieveData(
                    uriInfo.getStartEntitySet(),
                    uriInfo.getKeyPredicates(),
                    uriInfo.getFunctionImport(),
                    mapFunctionParameters(uriInfo.getFunctionImportParameters()),
                    uriInfo.getNavigationSegments());

            if (retrieved != null) {
                data.addAll((List<Object>) retrieved);
            }
        } catch (final ODataNotFoundException e) {
            data.clear();
        }

        final EdmEntitySet entitySet = uriInfo.getTargetEntitySet();
        final EdmEntityType entityType = entitySet.getEntityType();

        final List<Map<String, Object>> values = new ArrayList<Map<String, Object>>();

        for (final Object entryData : data) {
            values.add(getStructuralTypeValueMap(entryData, entityType));
        }

        final EntityProviderWriteProperties feedProperties =
                EntityProviderWriteProperties
                        .serviceRoot(getContext().getPathInfo().getServiceRoot())
                        .build();

        return EntityProvider.writeFeed(contentType, entitySet, values, feedProperties);
    }

    @Override
    public ODataResponse countEntitySet(final GetEntitySetCountUriInfo uriInfo, final String contentType)
            throws ODataException {

        final List<Object> data = new ArrayList<Object>();

        try {
            @SuppressWarnings("unchecked")
            final List<?> retrieved = (List<?>) retrieveData(
                    uriInfo.getStartEntitySet(),
                    uriInfo.getKeyPredicates(),
                    uriInfo.getFunctionImport(),
                    mapFunctionParameters(uriInfo.getFunctionImportParameters()),
                    uriInfo.getNavigationSegments());

            if (retrieved != null) {
                data.addAll((List<Object>) retrieved);
            }
        } catch (final ODataNotFoundException e) {
            data.clear();
        }

        return EntityProvider.writeText(String.valueOf(data.size()));
    }

    @Override
    public ODataResponse readEntity(final GetEntityUriInfo uriInfo, final String contentType)
            throws ODataException {

        final Object data = retrieveData(
                uriInfo.getStartEntitySet(),
                uriInfo.getKeyPredicates(),
                uriInfo.getFunctionImport(),
                mapFunctionParameters(uriInfo.getFunctionImportParameters()),
                uriInfo.getNavigationSegments());

        if (data == null) {
            throw new ODataNotFoundException(ODataNotFoundException.ENTITY);
        }

        final ExpandSelectTreeNode expandSelectTreeNode =
                UriParser.createExpandSelectTree(uriInfo.getSelect(), uriInfo.getExpand());

        return ODataResponse.fromResponse(
                writeEntry(
                        uriInfo.getTargetEntitySet(),
                        expandSelectTreeNode,
                        data,
                        contentType))
                .build();
    }

    @Override
    public ODataResponse executeFunctionImport(final GetFunctionImportUriInfo uriInfo, final String contentType)
            throws ODataException {

        final EdmFunctionImport functionImport = uriInfo.getFunctionImport();

        final Object data = dataSource.readData(
                functionImport,
                mapFunctionParameters(uriInfo.getFunctionImportParameters()),
                null);

        if (data == null) {
            throw new ODataNotFoundException(ODataHttpException.COMMON);
        }

        if (functionImport.getReturnType() == null) {
            return EntityProvider.writeText("");
        }

        final EdmType type = functionImport.getReturnType().getType();

        return EntityProvider.writeText(String.valueOf(data));
    }

    private Map<String, Object> mapFunctionParameters(final Map<?, ?> functionImportParameters)
            throws EdmSimpleTypeException {

        if (functionImportParameters == null || functionImportParameters.isEmpty()) {
            return Collections.emptyMap();
        }

        final Map<String, Object> parameterMap = new HashMap<String, Object>();

        for (final Map.Entry<?, ?> entry : functionImportParameters.entrySet()) {
            parameterMap.put(String.valueOf(entry.getKey()), entry.getValue());
        }

        return parameterMap;
    }

    private Object retrieveData(
            final EdmEntitySet startEntitySet,
            final List<KeyPredicate> keyPredicates,
            final EdmFunctionImport functionImport,
            final Map<String, Object> functionImportParameters,
            final List<NavigationSegment> navigationSegments)
            throws ODataException {

        final Map<String, Object> keys = mapKey(keyPredicates);

        final ODataContext context = getContext();

        final int timingHandle =
                context.startRuntimeMeasurement(
                        getClass().getSimpleName(),
                        "retrieveData");

        try {
            if (functionImport != null) {
                return dataSource.readData(
                        functionImport,
                        functionImportParameters,
                        keys);
            }

            return dataSource.readData(
                    startEntitySet,
                    keys);

        } finally {
            context.stopRuntimeMeasurement(timingHandle);
        }
    }

    private Map<String, Object> mapKey(final List<KeyPredicate> keyPredicates)
            throws ODataException {

        if (keyPredicates == null || keyPredicates.isEmpty()) {
            return Collections.emptyMap();
        }

        final Map<String, Object> keys = new HashMap<String, Object>();

        for (final KeyPredicate keyPredicate : keyPredicates) {
            final EdmProperty property = (EdmProperty) keyPredicate.getProperty();
            final EdmSimpleType type = (EdmSimpleType) property.getType();

            keys.put(
                    property.getName(),
                    type.valueOfString(
                            keyPredicate.getLiteral(),
                            null,
                            property.getFacets(),
                            type.getDefaultType()));
        }

        return keys;
    }

    private <T> ODataResponse writeEntry(
            final EdmEntitySet entitySet,
            final ExpandSelectTreeNode expandSelectTree,
            final T data,
            final String contentType)
            throws ODataException {

        final EdmEntityType entityType = entitySet.getEntityType();

        final Map<String, Object> values =
                getStructuralTypeValueMap(data, entityType);

        final ODataContext context = getContext();

        final EntityProviderWriteProperties writeProperties =
                EntityProviderWriteProperties
                        .serviceRoot(context.getPathInfo().getServiceRoot())
                        .expandSelectTree(expandSelectTree)
                        .callbacks(getCallbacks(data, entityType))
                        .build();

        final int timingHandle =
                context.startRuntimeMeasurement(
                        "EntityProvider",
                        "writeEntry");

        try {
            return EntityProvider.writeEntry(
                    contentType,
                    entitySet,
                    values,
                    writeProperties);
        } finally {
            context.stopRuntimeMeasurement(timingHandle);
        }
    }

    private <T> Map<String, ODataCallback> getCallbacks(
            final T data,
            final EdmEntityType entityType)
            throws EdmException {

        final List<String> navigationPropertyNames =
                entityType.getNavigationPropertyNames();

        if (navigationPropertyNames.isEmpty()) {
            return null;
        }

        final WriteCallback callback = new WriteCallback(data);

        final Map<String, ODataCallback> callbacks =
                new HashMap<String, ODataCallback>();

        for (final String name : navigationPropertyNames) {
            callbacks.put(name, callback);
        }

        return callbacks;
    }

    private final class WriteCallback implements OnWriteEntryContent, OnWriteFeedContent {

        private final Object data;

        private WriteCallback(final Object data) {
            this.data = data;
        }

        @Override
        public WriteFeedCallbackResult retrieveFeedResult(final WriteFeedCallbackContext context)
                throws ODataApplicationException {

            final WriteFeedCallbackResult result =
                    new WriteFeedCallbackResult();

            result.setFeedData(new ArrayList<Map<String, Object>>());

            return result;
        }

        @Override
        public WriteEntryCallbackResult retrieveEntryResult(final WriteEntryCallbackContext context)
                throws ODataApplicationException {

            final WriteEntryCallbackResult result =
                    new WriteEntryCallbackResult();

            result.setEntryData(Collections.<String, Object>emptyMap());

            return result;
        }
    }

    private <T> Object getPropertyValue(
            final T data,
            final List<EdmProperty> propertyPath)
            throws ODataException {

        Object dataObject = data;

        for (final EdmProperty property : propertyPath) {
            if (dataObject != null) {
                dataObject = valueAccess.getPropertyValue(dataObject, property);
            }
        }

        return dataObject;
    }

    private <T> Map<String, Object> getSimpleTypeValueMap(
            final T data,
            final List<EdmProperty> propertyPath)
            throws ODataException {

        final EdmProperty property =
                propertyPath.get(propertyPath.size() - 1);

        final Map<String, Object> valueMap =
                new HashMap<String, Object>();

        valueMap.put(
                property.getName(),
                getPropertyValue(data, propertyPath));

        return valueMap;
    }

    private <T> Map<String, Object> getStructuralTypeValueMap(
            final T data,
            final EdmStructuralType type)
            throws ODataException {

        final Map<String, Object> typeMap =
                new HashMap<String, Object>();

        if (type == null) {
            return typeMap;
        }

        final java.util.List<String> propertyNames = type.getPropertyNames();

        if (propertyNames == null || propertyNames.isEmpty()) {
            return typeMap;
        }

        for (final String propertyName : propertyNames) {
            final EdmProperty property =
                    (EdmProperty) type.getProperty(propertyName);

            Object value = null;

            try {
                value = valueAccess.getPropertyValue(data, property);
            } catch (Exception e) {
                // Defensive: if property access fails, set null and continue
                value = null;
            }

            typeMap.put(propertyName, value);
        }

        return typeMap;
    }
}