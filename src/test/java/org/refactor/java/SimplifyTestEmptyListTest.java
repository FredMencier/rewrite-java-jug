package org.refactor.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.DocumentExample;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

class SimplifyTestEmptyListTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new SimplifyTestEmptyListRecipes());
    }

    @DocumentExample
    @Test
    void shouldUseIsEmptyMethod() {
        rewriteRun(
                //language=java
                java(
                        """
                                import java.util.List;
                                
                                class MyClass {
                                
                                    boolean myMethod(List<String> myList) {
                                        return myList.size() == 0;
                                    }
                                }
                                """,
                        """
                                import java.util.List;
                                
                                class MyClass {
                                
                                    boolean myMethod(List<String> myList) {
                                        return myList.isEmpty();
                                    }
                                }
                                """
                )
        );
    }
}