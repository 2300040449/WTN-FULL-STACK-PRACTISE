interface Identifiable {
  id: number;
}

class Person implements Identifiable {
  constructor(public id: number, public name: string) {}
  describe(): string {
    return `${this.name} (ID: ${this.id})`;
  }
}

class Student extends Person {
  constructor(
    id: number,
    name: string,
    public department: string,
    public marks: number
  ) {
    super(id, name);
  }

  getResult(): string {
    return this.marks >= 40 ? "Pass" : "Fail";
  }

  override describe(): string {
    return `${super.describe()} | Dept: ${this.department} | Marks: ${this.marks} (${this.getResult()})`;
  }
}

const students: Student[] = [
  new Student(1, "Aarav Sharma", "CSE", 88.5),
  new Student(2, "Priya Nair", "ECE", 92.0),
  new Student(3, "Rohan Verma", "IT", 36.0),
];

function printStudents(list: Student[]): void {
  for (const s of list) {
    console.log(s.describe());
  }
}

printStudents(students);
