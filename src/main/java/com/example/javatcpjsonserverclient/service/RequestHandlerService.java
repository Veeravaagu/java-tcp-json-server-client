package com.example.javatcpjsonserverclient.service;

import com.example.javatcpjsonserverclient.model.Request;
import com.example.javatcpjsonserverclient.model.Response;
import com.example.javatcpjsonserverclient.parser.JsonMessageParser;
import com.example.javatcpjsonserverclient.parser.JsonParsingException;

import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestHandlerService {

    private static final Logger LOGGER = Logger.getLogger(RequestHandlerService.class.getName());

    private final JsonMessageParser parser;
    private final RequestValidator validator;
    private final RequestProcessor processor;
    private final ResponseFactory responseFactory;

    public RequestHandlerService() {
        this(new JsonMessageParser(), new RequestValidator(), new RequestProcessor(), new ResponseFactory());
    }

    public RequestHandlerService(
            JsonMessageParser parser,
            RequestValidator validator,
            RequestProcessor processor,
            ResponseFactory responseFactory
    ) {
        this.parser = parser;
        this.validator = validator;
        this.processor = processor;
        this.responseFactory = responseFactory;
    }

    public Response handle(String rawRequest) {
        Request request = null;
        try {
            request = parser.parseRequest(rawRequest);
            ValidationResult validationResult = validator.validate(request);
            if (!validationResult.isValid()) {
                LOGGER.warning("event=request_validation_failed requestId=" + request.getRequestId()
                        + " errorCode=" + validationResult.getErrorCode());
                return responseFactory.error(
                        request.getRequestId(),
                        validationResult.getErrorCode(),
                        validationResult.getMessage()
                );
            }
            return responseFactory.success(
                    request.getRequestId(),
                    processor.process(request),
                    "Request processed successfully."
            );
        } catch (JsonParsingException exception) {
            LOGGER.warning(() -> "event=request_parsing_failed errorCode=MALFORMED_JSON");
            return responseFactory.error(null, "MALFORMED_JSON", exception.getMessage());
        } catch (Exception exception) {
            LOGGER.log(Level.SEVERE, "event=request_processing_failed errorCode=INTERNAL_ERROR", exception);
            return responseFactory.error(request != null ? request.getRequestId() : null, "INTERNAL_ERROR", "Internal server error.");
        }
    }
}
