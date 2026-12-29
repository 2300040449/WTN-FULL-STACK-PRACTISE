export const STUDENTS = [
  { id: 1, name: "Aarav Sharma", department: "CSE", marks: 88.5 },
  { id: 2, name: "Priya Nair", department: "ECE", marks: 92.0 },
  { id: 3, name: "Rohan Verma", department: "CSE", marks: 76.0 },
  { id: 4, name: "Sneha Reddy", department: "IT", marks: 94.5 },
  { id: 5, name: "Kiran Rao", department: "MECH", marks: 68.0 },
];

export function Header() {
  return <header><h1>Student Management Portal</h1></header>;
}

export function Footer() {
  return <footer><p>Wipro TalentNext — Day 15 React Components</p></footer>;
}

export function StudentCard({ student }) {
  return (
    <article className="student-card">
      <h3>{student.name}</h3>
      <p>ID: {student.id} | Dept: {student.department} | Marks: {student.marks}</p>
    </article>
  );
}

export function StudentList({ students = STUDENTS }) {
  return <div>{students.map((s) => <StudentCard key={s.id} student={s} />)}</div>;
}

export default function App() {
  return (
    <main>
      <Header />
      <StudentList />
      <Footer />
    </main>
  );
}
