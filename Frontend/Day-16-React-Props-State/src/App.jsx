import { useState } from "react";

const PASS_THRESHOLD = 40;

const INITIAL_STUDENTS = [
  { id: 1, name: "Aarav Sharma", department: "CSE", marks: 88.5 },
  { id: 2, name: "Priya Nair", department: "ECE", marks: 92.0 },
  { id: 3, name: "Rohan Verma", department: "IT", marks: 35.0 },
];

export function StudentCard({ id, name, department, marks }) {
  return (
    <div>
      <strong>{name}</strong> (ID: {id}) — {department} — {marks} ({marks >= PASS_THRESHOLD ? "Pass" : "Fail"})
    </div>
  );
}

export default function App() {
  const [count, setCount] = useState(0);
  const [query, setQuery] = useState("");
  const [scores, setScores] = useState("80, 90, 75");

  const parsed = scores.split(",").map(Number).filter((n) => !Number.isNaN(n));
  const total = parsed.reduce((a, b) => a + b, 0);
  const average = parsed.length ? total / parsed.length : 0;
  const filtered = INITIAL_STUDENTS.filter((s) =>
    s.name.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <main>
      <section>
        <h2>Counter (useState)</h2>
        <button onClick={() => setCount((c) => c + 1)}>Count: {count}</button>
      </section>
      <section>
        <h2>Marks Calculator (Pass ≥ {PASS_THRESHOLD})</h2>
        <input value={scores} onChange={(e) => setScores(e.target.value)} />
        <p>Total: {total} | Average: {average.toFixed(2)} | Result: {average >= PASS_THRESHOLD ? "Pass" : "Fail"}</p>
      </section>
      <section>
        <h2>Student Search</h2>
        <input placeholder="Search by name" value={query} onChange={(e) => setQuery(e.target.value)} />
        {filtered.map((s) => <StudentCard key={s.id} {...s} />)}
      </section>
    </main>
  );
}
