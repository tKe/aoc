package driver

import "fmt"

type Registry struct {
	solutions map[SolutionCoordinate][]Solution
}

type SolutionCoordinate struct {
	Year int
	Day  int
}

type SolutionPart func(input string) (fmt.Stringer, error)

type Solution interface {
	Part1(input string) (fmt.Stringer, error)
	Part2(input string) (fmt.Stringer, error)
}

type solutionWithName interface {
	Solution
	Name() string
}

func (r *Registry) RegisterSolution(coordinate SolutionCoordinate, solutions ...Solution) {
	if _, ok := r.solutions[coordinate]; !ok {
		r.solutions[coordinate] = make([]Solution, 0)
	}
	r.solutions[coordinate] = append(r.solutions[coordinate], solutions...)
}

func RegisterSolutions(year, day int, solution ...Solution) {
	registry.RegisterSolution(SolutionCoordinate{Year: year, Day: day}, solution...)
}

var registry = Registry{solutions: make(map[SolutionCoordinate][]Solution)}

func FuncSolution(opts ...SolutionOpt) Solution {
	s := simpleSolution{}
	for _, opt := range opts {
		opt(&s)
	}
	return s
}

func NamedSolution(name string, part1 SolutionPart, part2 SolutionPart) Solution {
	return simpleSolution{
		name:  name,
		part1: part1,
		part2: part2,
	}
}

type simpleSolution struct {
	name  string
	part1 SolutionPart
	part2 SolutionPart
}

func (s simpleSolution) Name() string {
	if s.name == "" {
		return "Default"
	}
	return s.name
}

func (s simpleSolution) Part1(input string) (fmt.Stringer, error) {
	return s.part1(input)
}

func (s simpleSolution) Part2(input string) (fmt.Stringer, error) {
	return s.part2(input)
}

type SolutionOpt func(solution *simpleSolution)

func WithName(name string) SolutionOpt {
	return func(solution *simpleSolution) {
		solution.name = name
	}
}

func WithPart1(part SolutionPart) SolutionOpt {
	return func(solution *simpleSolution) {
		solution.part1 = part
	}
}

func WithPart2(part SolutionPart) SolutionOpt {
	return func(solution *simpleSolution) {
		solution.part2 = part
	}
}
