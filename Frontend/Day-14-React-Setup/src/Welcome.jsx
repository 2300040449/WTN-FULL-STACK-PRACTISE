export default function Welcome({ name = "Bhanu Teja", department = "CSE", program = "Wipro TalentNext" }) {
  return (
    <section className="welcome-card">
      <h2>Welcome to {program}</h2>
      <p><strong>Student:</strong> {name}</p>
      <p><strong>Department:</strong> {department}</p>
    </section>
  );
}
