#pip3 install z3-solver
#python3 z3.py
 
from z3 import Real, Solver, sat

def P(name):
    return Real(name + ".x"), Real(name + ".y")

s = Solver()

# Z3 program with X here

if s.check() == sat:
    m = s.model()
    for name, (x, y) in [("X", X)]:
        print(name, "=", (m[x], m[y]))
else:
    print("IllegalState: no solution")
