package com.capmtrainings.dbboot.processor;

import java.util.List;
import java.util.Map;

import org.apache.olingo.odata2.annotation.processor.core.datasource.DataSource;
import org.apache.olingo.odata2.api.edm.EdmEntitySet;
import org.apache.olingo.odata2.api.edm.EdmException;
import org.apache.olingo.odata2.api.edm.EdmFunctionImport;
import org.apache.olingo.odata2.api.exception.ODataApplicationException;
import org.apache.olingo.odata2.api.exception.ODataNotFoundException;
import org.apache.olingo.odata2.api.exception.ODataNotImplementedException;

public interface MyODataSource extends DataSource {

    public List<?> readData(
            EdmEntitySet entitySet)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException;

    public Object readData(
            EdmEntitySet entitySet,
            Map<String, Object> keys)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException;

    public Object readData(
            EdmFunctionImport function,
            Map<String, Object> parameters,
            Map<String, Object> keys)
            throws ODataNotImplementedException,
            ODataNotFoundException,
            EdmException,
            ODataApplicationException;

    void writeBinaryData(EdmEntitySet entitySet, Object mediaLinkEntryData, byte[] binaryData)
            throws ODataNotImplementedException, ODataNotFoundException, EdmException, ODataApplicationException;
}
