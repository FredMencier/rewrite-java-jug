package org.refactor.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

public class MyRecipeTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipeFromResources("org.fredmencier.MyRecipe")
                .parser(JavaParser.fromJavaVersion());
    }

    @Test
    void shouldRemoveUnusedImports() {
        rewriteRun(
                //language=java
                java(
                        """
                                import java.util.List;
                                
                                class MyClass {
                                
                                    void method() {
                                        System.out.println("Hello, World!");
                                    }
                                }
                                """,
                        """
                                
                                class MyClass {
                                
                                    void method() {
                                        System.out.println("Hello, World!");
                                    }
                                }
                                """
                )
        );
    }

    @Test
    void shouldAvoidNullWhenUseEquals() {
        rewriteRun(
                //language=java
                java(
                        """
                                class MyClass {
                                
                                    void method(String info) {
                                        String message = null;
                                        if (message.equals("TEST")) {
                                            System.out.println(message);
                                        }
                                    }
                                }
                                """,
                        """
                                class MyClass {
                                
                                    void method(String info) {
                                        String message = null;
                                        if ("TEST".equals(message)) {
                                            System.out.println(message);
                                        }
                                    }
                                }
                                """
                )
        );
    }
}
