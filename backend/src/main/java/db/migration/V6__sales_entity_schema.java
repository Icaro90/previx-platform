package db.migration;

import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

/** Aligns legacy sales columns with the current persistence entity without discarding stored values. */
public class V6__sales_entity_schema extends BaseJavaMigration {
    @Override
    public void migrate(Context context) throws Exception {
        try (Statement statement = context.getConnection().createStatement()) {
            statement.execute("ALTER TABLE sales RENAME COLUMN product_type TO equipment_type");
            statement.execute("ALTER TABLE sales RENAME COLUMN sold_at TO sale_date");
            statement.execute("ALTER TABLE sales ADD COLUMN notes VARCHAR(1000)");
        }
    }
}
