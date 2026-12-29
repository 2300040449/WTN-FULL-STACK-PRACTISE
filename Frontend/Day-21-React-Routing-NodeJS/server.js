const http = require("http");

const students = [
  { studentId: 1, studentName: "Aarav Sharma", department: "CSE", marks: 88.5 },
  { studentId: 2, studentName: "Priya Nair", department: "ECE", marks: 92.0 },
];

const server = http.createServer((req, res) => {
  if (req.url === "/students" && req.method === "GET") {
    res.writeHead(200, { "Content-Type": "application/json" });
    res.end(JSON.stringify(students));
    return;
  }
  if (req.url.startsWith("/students/") && req.method === "GET") {
    const id = Number(req.url.split("/")[2]);
    const found = students.find((s) => s.studentId === id);
    res.writeHead(found ? 200 : 404, { "Content-Type": "application/json" });
    res.end(JSON.stringify(found || { error: "Student not found" }));
    return;
  }
  res.writeHead(404, { "Content-Type": "application/json" });
  res.end(JSON.stringify({ error: "Not found" }));
});

if (require.main === module) {
  const port = process.env.PORT || 3001;
  server.listen(port, () => console.log(`Node Student API running on http://localhost:${port}/students`));
}

module.exports = { server, students };
