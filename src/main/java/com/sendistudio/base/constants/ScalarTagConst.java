package com.sendistudio.base.constants;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.sendistudio.base.constants.types.ScalarTagType;

import lombok.Getter;

@Getter
@Component
public class ScalarTagConst {

    public static final String API_DOCS = "API Docs";
    public static final String HEALTH_CHECK = "Health Check";
    public static final String SECURITY = "Security";
    // reference module: delete together with domain/note when the project starts
    public static final String NOTES = "Notes";

    private final List<ScalarTagType> allTags = new ArrayList<>();

    public ScalarTagConst() {
        allTags.add(new ScalarTagType(1, API_DOCS, "Endpoints for API documentation and schema"));
        allTags.add(new ScalarTagType(2, HEALTH_CHECK, "Endpoints for health checks"));
        allTags.add(new ScalarTagType(3, SECURITY, "CSRF token for state-changing requests"));
        allTags.add(new ScalarTagType(10, NOTES, "Reference CRUD module: notes owned by the signed-in user"));
    }
}
