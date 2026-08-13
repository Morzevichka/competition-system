import type {
  CompetitionParticipantRequest,
  CompetitionCriteriaRequest,
  CompetitionJudgeRequest,
  CompetitionScheduleRequest,
  CompetitionScheduleDraft,
  CompetitionDraft,
  CompetitionParticipantDraft,
  CompetitionCriteriaDraft,
  CompetitionJudgeDraft,
  CompetitionRequest,
  CompetitionInfoDraft,
  CompetitionInfoRequest
} from '~/features/competitions/competition';

const createDraft = (): CompetitionDraft => ({
  info: {
    name: '',
    date: '',
    time: ''
  } as CompetitionInfoDraft,
  participants: [] as CompetitionParticipantDraft[],
  judges: [] as CompetitionJudgeDraft[],
  criteria: [] as CompetitionCriteriaDraft[],
  schedule: [] as CompetitionScheduleDraft[]
});

export const useCompetitionDraft = () => {
  const model = useState<CompetitionDraft>('competition:new', createDraft);

  const reset = () => {
    model.value = createDraft();
  };

  const toRequest = (): CompetitionRequest => {
    return {
      info: toInfoRequest(),
      participants: toParticipantsRequest(),
      judges: toJudgesRequest(),
      criteria: toCriteriaRequest(),
      schedule: toScheduleRequest()
    };
  };

  const toInfoRequest = (): CompetitionInfoRequest => {
    const { name, date, time } = model.value.info;

    return {
      name,
      date: `${date}T${time}:00.000`
    }
  };

  const toParticipantsRequest = (): CompetitionParticipantRequest[] =>
    model.value.participants.map(participant => ({
      group_number: participant.group_number,
      game_number: participant.game_number,
      position: participant.position, 
      pilot_id: participant.pilot_id,
      car_id: participant.car_id,
    }));

  const toJudgesRequest = (): CompetitionJudgeRequest[] =>
    model.value.judges.map(judge => ({
      judge_id: judge.judge_id,
    }));

  const toCriteriaRequest = (): CompetitionCriteriaRequest[] =>
    model.value.criteria.map(criteria => ({
      criteria_id: criteria.criteria_id,
      max_score: criteria.max_score,
      position: criteria.position,
      judge_id: criteria.judge_id,
    }));

  const toScheduleRequest = (): CompetitionScheduleRequest[] =>
    model.value.schedule.map(sch => ({
      name: sch.name,
      start_date: sch.start_date,
      end_date: sch.end_date
    }));

  return {
    model,
    reset,
    toRequest
  };
};