import { useEffect, useMemo, useState } from "react";
import "./table-controls.css";

export const TABLE_PAGE_SIZES = [10, 25, 50];

function compareValues(left, right) {
  if (left == null && right == null) return 0;
  if (left == null) return 1;
  if (right == null) return -1;
  if (typeof left === "number" && typeof right === "number") return left - right;
  if (left instanceof Date && right instanceof Date) return left.getTime() - right.getTime();
  return String(left).localeCompare(String(right), "pt-BR", { numeric: true, sensitivity: "base" });
}

export function useTableControls(rows, columns, resetKey) {
  const [sortBy, setSortBy] = useState("");
  const [direction, setDirection] = useState("asc");
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(TABLE_PAGE_SIZES[0]);

  useEffect(() => { setPage(0); }, [resetKey]);

  const sortedRows = useMemo(() => {
    if (!sortBy || !columns[sortBy]) return rows;
    const getter = columns[sortBy];
    const sign = direction === "asc" ? 1 : -1;
    return [...rows].sort((left, right) => sign * compareValues(getter(left), getter(right)));
  }, [columns, direction, rows, sortBy]);

  const total = sortedRows.length;
  const totalPages = Math.max(1, Math.ceil(total / pageSize));
  const currentPage = Math.min(page, totalPages - 1);
  const start = total === 0 ? 0 : currentPage * pageSize + 1;
  const end = Math.min(total, (currentPage + 1) * pageSize);
  const pageRows = sortedRows.slice(currentPage * pageSize, (currentPage + 1) * pageSize);

  useEffect(() => {
    if (page !== currentPage) setPage(currentPage);
  }, [currentPage, page]);

  function requestSort(column) {
    if (!columns[column]) return;
    if (sortBy === column) setDirection((value) => value === "asc" ? "desc" : "asc");
    else { setSortBy(column); setDirection("asc"); }
    setPage(0);
  }

  function changePageSize(value) {
    setPageSize(Number(value));
    setPage(0);
  }

  return { pageRows, sortBy, direction, requestSort, page: currentPage, pageSize, changePageSize, setPage, total, totalPages, start, end };
}

export function SortableHeader({ label, column, sortBy, direction, onSort, className }) {
  const active = sortBy === column;
  const ariaSort = active ? (direction === "asc" ? "ascending" : "descending") : "none";
  const nextDirection = active && direction === "asc" ? "decrescente" : "crescente";
  return <th scope="col" aria-sort={ariaSort} className={className}>
    <button className="table-sort-button" type="button" onClick={() => onSort(column)} aria-label={`Ordenar por ${label}, ordem ${nextDirection}`}>
      {label}<span className="table-sort-indicator" aria-hidden="true">{active ? (direction === "asc" ? "▲" : "▼") : "↕"}</span>
    </button>
  </th>;
}

export function TablePagination({ table, label = "itens" }) {
  return <nav className="table-pagination" aria-label={`Paginação: ${label}`}>
    <span className="table-pagination-range" aria-live="polite">{table.start}–{table.end} de {table.total}</span>
    <label className="table-page-size">Itens por página
      <select value={table.pageSize} onChange={(event) => table.changePageSize(event.target.value)} aria-label={`Itens por página: ${label}`}>
        {TABLE_PAGE_SIZES.map((size) => <option value={size} key={size}>{size}</option>)}
      </select>
    </label>
    <div className="table-pagination-actions">
      <button type="button" onClick={() => table.setPage((value) => Math.max(0, value - 1))} disabled={table.page === 0} aria-label="Página anterior">Anterior</button>
      <span>Página {table.total ? table.page + 1 : 0} de {table.total ? table.totalPages : 0}</span>
      <button type="button" onClick={() => table.setPage((value) => Math.min(table.totalPages - 1, value + 1))} disabled={!table.total || table.page + 1 >= table.totalPages} aria-label="Próxima página">Próxima</button>
    </div>
  </nav>;
}
