package org.refactor.java;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Preconditions;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.ChangeType;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.RemoveAnnotation;
import org.openrewrite.java.TypeMatcher;
import org.openrewrite.java.search.FindAnnotations;
import org.openrewrite.java.search.UsesType;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.J.Annotation;
import org.openrewrite.java.tree.J.FieldAccess;
import org.openrewrite.java.tree.J.Identifier;

import java.util.Objects;

public class RefactorTemporalAnnotation extends Recipe {

    private static final String TEMPORAL_ANNOTATION = "jakarta.persistence.Temporal";
    private static final String ENTITY_ANNOTATION = "jakarta.persistence.Entity";
    private static final String DATE_TYPE = "java.util.Date";
    private static final String JAVA_TIME_LOCAL_DATE = "java.time.LocalDate";

    @Override
    public String getDisplayName() {
        return "Refactor @Temporal annotation java.util.Date fields to java.time API";
    }

    @Override
    public String getDescription() {
        return "Replace java.util.Date fields annotated with @Temporal "
                + " with java.time.LocalDate, java.time.LocalTime or java.time.LocalDateTime.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(
                new UsesType<>(ENTITY_ANNOTATION, true),
                new TemporalRefactorVisitor()
        );
    }

    private static class TemporalRefactorVisitor extends JavaIsoVisitor<ExecutionContext> {

        private static final TypeMatcher DATE_MATCHER = new TypeMatcher(DATE_TYPE);

        @Override
        public J.@NotNull VariableDeclarations visitVariableDeclarations(J.@NotNull VariableDeclarations multiVariable, @NotNull ExecutionContext ctx) {
            J.VariableDeclarations decls = super.visitVariableDeclarations(multiVariable, ctx);

            if (!DATE_MATCHER.matches(decls.getTypeExpression())) {
                return decls;
            }

            Annotation temporalAnnotation = FindAnnotations.find(decls, TEMPORAL_ANNOTATION).stream()
                    .findFirst()
                    .orElse(null);

            if (temporalAnnotation == null) {
                return decls;
            }

            // Extract the enum constant (DATE or TIMESTAMP)
            String temporalConstant = Objects.requireNonNull(temporalAnnotation.getArguments()).stream()
                    .findFirst()
                    .map(arg -> {
                        if (arg instanceof FieldAccess) {
                            return ((FieldAccess) arg).getSimpleName();
                        }
                        if (arg instanceof Identifier) {
                            return ((Identifier) arg).getSimpleName();
                        }
                        return arg.toString();
                    })
                    .orElse("");

            String newTypeToUse;
            switch (temporalConstant) {
                case "DATE":
                    newTypeToUse = JAVA_TIME_LOCAL_DATE;
                    break;
                default:
                    newTypeToUse = null;
                    break;
            }

            if (newTypeToUse == null) {
                return decls;
            }

            doAfterVisit(new RemoveAnnotation(TEMPORAL_ANNOTATION).getVisitor());
            decls = (J.VariableDeclarations) new ChangeType(DATE_TYPE, newTypeToUse, null).getVisitor().visitNonNull(decls, ctx);

            maybeRemoveImport(DATE_TYPE);
            maybeAddImport(newTypeToUse);
            return decls;
        }
    }
}
