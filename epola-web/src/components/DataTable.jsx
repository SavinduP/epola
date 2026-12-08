/**
 * A plain table on desktop that turns into one card per row on phones (each
 * value shows its column name). columns: [{ key, label, num?, render?(row) }].
 */
export default function DataTable({ columns, rows, rowKey = 'id', caption, rowProps }) {
    return (
        <div className="table-wrap">
            <table className="data-table stack-on-phone">
                {caption && <caption className="sr-only">{caption}</caption>}
                <thead>
                <tr>
                    {columns.map((c) => (
                        <th key={c.key} scope="col" className={c.num ? 'num' : undefined}>
                            {c.label}
                        </th>
                    ))}
                </tr>
                </thead>
                <tbody>
                {rows.map((row) => (
                    <tr key={typeof rowKey === 'function' ? rowKey(row) : row[rowKey]} {...(rowProps?.(row) ?? {})}>
                        {columns.map((c) => (
                            <td key={c.key} data-label={c.label} className={c.num ? 'num' : undefined}>
                                {c.render ? c.render(row) : row[c.key]}
                            </td>
                        ))}
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
}