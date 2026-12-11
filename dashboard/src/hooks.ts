import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from './api';
import type { BenchmarkInput, TaskInput } from './types';

export function useTasks() {
  return useQuery({ queryKey: ['tasks'], queryFn: api.listTasks });
}

export function useModels() {
  return useQuery({ queryKey: ['models'], queryFn: api.listModels });
}

export function useBenchmarks() {
  return useQuery({ queryKey: ['benchmarks'], queryFn: api.listBenchmarks });
}

export function useBenchmark(id: string) {
  return useQuery({
    queryKey: ['benchmark', id],
    queryFn: () => api.getBenchmark(id),
    refetchInterval: (query) => (query.state.data?.status === 'RUNNING' ? 2000 : false),
  });
}

export function useSummary(id: string, running: boolean, scoring: boolean) {
  return useQuery({
    queryKey: ['summary', id],
    queryFn: () => api.summary(id),
    refetchInterval: (query) => {
      const unscored = query.state.data?.some((row) => row.evaluated < row.succeeded) ?? false;
      return running || (scoring && unscored) ? 2000 : false;
    },
  });
}

export function useExecutions(id: string, running: boolean, scoring: boolean) {
  return useQuery({
    queryKey: ['executions', id],
    queryFn: () => api.executions(id),
    refetchInterval: (query) => {
      const unscored = query.state.data?.some((row) => row.success && row.score === null) ?? false;
      return running || (scoring && unscored) ? 2000 : false;
    },
  });
}

export function useCreateTask() {
  const client = useQueryClient();
  return useMutation({
    mutationFn: (input: TaskInput) => api.createTask(input),
    onSuccess: () => client.invalidateQueries({ queryKey: ['tasks'] }),
  });
}

export function useDeleteTask() {
  const client = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => api.deleteTask(id),
    onSuccess: () => client.invalidateQueries({ queryKey: ['tasks'] }),
  });
}

export function useCreateBenchmark() {
  const client = useQueryClient();
  return useMutation({
    mutationFn: (input: BenchmarkInput) => api.createBenchmark(input),
    onSuccess: () => client.invalidateQueries({ queryKey: ['benchmarks'] }),
  });
}

export function useDeleteBenchmark() {
  const client = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => api.deleteBenchmark(id),
    onSuccess: () => client.invalidateQueries({ queryKey: ['benchmarks'] }),
  });
}

export function useRunBenchmark(id: string) {
  const client = useQueryClient();
  return useMutation({
    mutationFn: () => api.runBenchmark(id),
    onSuccess: () => {
      client.invalidateQueries({ queryKey: ['benchmark', id] });
      client.invalidateQueries({ queryKey: ['summary', id] });
      client.invalidateQueries({ queryKey: ['executions', id] });
    },
  });
}

export function useEvaluateBenchmark(id: string) {
  const client = useQueryClient();
  return useMutation({
    mutationFn: () => api.evaluateBenchmark(id),
    onSuccess: () => {
      client.invalidateQueries({ queryKey: ['summary', id] });
      client.invalidateQueries({ queryKey: ['executions', id] });
    },
  });
}