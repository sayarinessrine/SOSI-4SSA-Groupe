<?php

namespace App\Controller;

use App\Entity\StressPrediction;
use App\Entity\UserWellbeingData;
use App\Service\StressAnalyzer;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\JsonResponse;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Component\Validator\Constraints as Assert;
use Symfony\Component\Validator\Validator\ValidatorInterface;

#[Route('/api/bien-etre')]
final class WellbeingController extends AbstractController
{
    private const FIELDS = UserWellbeingData::FIELDS;

    public function __construct(private readonly EntityManagerInterface $em, private readonly ValidatorInterface $validator, private readonly StressAnalyzer $analyzer) {}

    #[Route('/questionnaires', methods: ['POST'])]
    public function submit(Request $request): JsonResponse
    {
        try { $payload = $request->toArray(); } catch (\Throwable) { return $this->problem(400, 'Requête mal formée', 'Le corps doit être un objet JSON valide.'); }
        $constraints = ['gender' => new Assert\Optional([new Assert\Choice(choices: ['HOMME', 'FEMME'])]), 'age' => new Assert\Optional([new Assert\Type('integer'), new Assert\Range(min: 10, max: 100)])];
        foreach (self::FIELDS as $field) $constraints[$field] = new Assert\Required([new Assert\Type('integer'), new Assert\Range(min: 1, max: 5)]);
        $errors = $this->validator->validate($payload, new Assert\Collection(fields: $constraints, allowExtraFields: false, allowMissingFields: false));
        if (count($errors)) {
            $details = [];
            foreach ($errors as $error) $details[trim($error->getPropertyPath(), '[]')] = $error->getMessage();
            return new JsonResponse(['title' => 'Données invalides', 'detail' => 'Un ou plusieurs champs sont invalides.', 'erreurs' => $details], 400);
        }

        $userId = $this->userId($request);
        $data = new UserWellbeingData($userId, $payload['gender'] ?? null, $payload['age'] ?? null, $payload);
        $result = $this->analyzer->analyze($data);
        $prediction = new StressPrediction($userId, $data, $result['type'], $result['confidence'], $result['score'], $result['recommendations']);
        $this->em->persist($data);
        $this->em->persist($prediction);
        $this->em->flush();

        return new JsonResponse($this->predictionView($prediction), Response::HTTP_CREATED);
    }

    #[Route('/questionnaires/mes', methods: ['GET'])]
    public function myQuestionnaires(Request $request): JsonResponse
    {
        $items = $this->em->getRepository(UserWellbeingData::class)->findBy(['userId' => $this->userId($request)], ['createdAt' => 'DESC']);
        return new JsonResponse(array_map(fn (UserWellbeingData $q) => ['id' => $q->getId(), 'gender' => $q->getGender(), 'age' => $q->getAge(), 'indicateurs' => $q->getIndicators(), 'createdAt' => $q->getCreatedAt()->format(DATE_ATOM)], $items));
    }

    #[Route('/predictions/mes', methods: ['GET'])]
    public function myPredictions(Request $request): JsonResponse
    {
        return new JsonResponse(array_map($this->predictionView(...), $this->predictions($this->userId($request))));
    }

    #[Route('/predictions/mes/derniere', methods: ['GET'])]
    public function latest(Request $request): JsonResponse
    {
        $items = $this->predictions($this->userId($request));
        return isset($items[0]) ? new JsonResponse($this->predictionView($items[0])) : $this->problem(404, 'Analyse introuvable', 'Aucune analyse disponible pour cet utilisateur.');
    }

    #[Route('/predictions/mes/evolution', methods: ['GET'])]
    public function evolution(Request $request): JsonResponse
    {
        $items = array_reverse($this->predictions($this->userId($request)));
        $points = array_map(fn (StressPrediction $p) => ['date' => $p->getCreatedAt()->format(DATE_ATOM), 'scoreStress' => $p->getScoreStress(), 'type' => $p->getPredictedStressType()->value], $items);
        if (count($points) < 2) return new JsonResponse(['tendance' => 'PAS_ASSEZ_DE_DONNEES', 'variation' => 0, 'points' => $points]);
        $variation = round($points[count($points) - 1]['scoreStress'] - $points[count($points) - 2]['scoreStress'], 2);
        $trend = abs($variation) < 5 ? 'STABLE' : ($variation < 0 ? 'EN_BAISSE' : 'EN_HAUSSE');
        return new JsonResponse(['tendance' => $trend, 'variation' => $variation, 'points' => $points]);
    }

    #[Route('/predictions/{id}', requirements: ['id' => '\\d+'], methods: ['GET'])]
    public function detail(int $id, Request $request): JsonResponse
    {
        $prediction = $this->em->getRepository(StressPrediction::class)->find($id);
        if (!$prediction || ($prediction->getUserId() !== $this->userId($request) && !$this->isAdmin($request))) return $this->problem(404, 'Analyse introuvable', 'Cette analyse est introuvable.');
        return new JsonResponse($this->predictionView($prediction));
    }

    #[Route('/predictions/{id}', requirements: ['id' => '\\d+'], methods: ['DELETE'])]
    public function delete(int $id, Request $request): Response
    {
        $prediction = $this->em->getRepository(StressPrediction::class)->find($id);
        if (!$prediction || ($prediction->getUserId() !== $this->userId($request) && !$this->isAdmin($request))) return $this->problem(404, 'Analyse introuvable', 'Cette analyse est introuvable.');
        $this->em->remove($prediction);
        $this->em->flush();
        return new Response(status: Response::HTTP_NO_CONTENT);
    }

    #[Route('/statistiques', methods: ['GET'])]
    public function statistics(Request $request): JsonResponse
    {
        if (!$this->isAdmin($request)) return $this->problem(403, 'Accès refusé', 'Les statistiques sont réservées à un administrateur.');
        $items = $this->em->getRepository(StressPrediction::class)->findAll();
        $counts = ['NO_STRESS' => 0, 'EUSTRESS' => 0, 'DISTRESS' => 0];
        $sum = 0.0;
        foreach ($items as $item) { ++$counts[$item->getPredictedStressType()->value]; $sum += $item->getScoreStress(); }
        return new JsonResponse(['totalAnalyses' => count($items), 'analysesParType' => $counts, 'scoreStressMoyen' => count($items) ? round($sum / count($items), 2) : 0]);
    }

    private function predictions(string $userId): array { return $this->em->getRepository(StressPrediction::class)->findBy(['userId' => $userId], ['createdAt' => 'DESC']); }
    private function userId(Request $request): string { return trim($request->headers->get('X-User-Id', 'utilisateur-test')) ?: 'utilisateur-test'; }
    private function isAdmin(Request $request): bool { return strtoupper((string) $request->headers->get('X-User-Role')) === 'ADMIN'; }
    private function predictionView(StressPrediction $p): array
    {
        return ['id' => $p->getId(), 'idQuestionnaire' => $p->getWellbeingData()->getId(), 'predictedStressType' => $p->getPredictedStressType()->value, 'predictedLabel' => $p->getPredictedLabel(), 'confidenceScore' => $p->getConfidenceScore(), 'scoreStress' => $p->getScoreStress(), 'modelVersion' => $p->getModelVersion(), 'recommendations' => $p->getRecommendations(), 'createdAt' => $p->getCreatedAt()->format(DATE_ATOM)];
    }
    private function problem(int $status, string $title, string $detail): JsonResponse { return new JsonResponse(['title' => $title, 'detail' => $detail], $status); }
}
