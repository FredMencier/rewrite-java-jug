package org.refactor.java;

import com.google.errorprone.refaster.annotation.AfterTemplate;
import com.google.errorprone.refaster.annotation.BeforeTemplate;
import org.openrewrite.java.template.RecipeDescriptor;

import java.util.List;

@RecipeDescriptor(
        name = "Simplify empty list testing expressions",
        description = "Simplify empty list testing."
)
public class SimplifyTestEmptyList {

    @RecipeDescriptor(
            name = "Replace `list.size() == 0` with `isEmpty()`",
            description = "Replace `list.size() == 0` with `isEmpty()`."
    )
    public static class ReplaceWithIsEmpty {

        @BeforeTemplate
        boolean equalsEmptyList(List<String> list) {
            return list.size() == 0;
        }

        @AfterTemplate
        boolean optimizedMethod(List<String> list) {
            return list.isEmpty();
        }
    }
}
